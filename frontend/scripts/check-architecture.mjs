import fs from "node:fs";
import path from "node:path";

const SRC_ROOT = path.resolve(process.cwd(), "src");

function walkFiles(dir) {
  if (!fs.existsSync(dir)) return [];
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  const files = [];
  for (const entry of entries) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name === "__tests__") continue;
      files.push(...walkFiles(full));
    } else if (/\.(ts|tsx)$/.test(entry.name) && !/\.test\.(ts|tsx)$/.test(entry.name)) {
      files.push(full);
    }
  }
  return files;
}

const violations = [];

// Regla FE-GOV-01: Componentes y páginas nunca llaman fetch() ni importan FetchHttpClient directamente (DIP).
for (const folder of ["components", "app"]) {
  for (const file of walkFiles(path.join(SRC_ROOT, folder))) {
    const content = fs.readFileSync(file, "utf8");
    const rel = path.relative(process.cwd(), file);
    if (/\bfetch\s*\(/.test(content)) {
      violations.push(`[FE-GOV-01] ${rel}: llamada directa a fetch(); usa un gateway en src/lib/api/`);
    }
    if (/from\s+["']@\/lib\/api\/(mesa|juego|billetera|puntuacion|reglas)Gateway["']/.test(content)) {
      violations.push(
        `[FE-GOV-01] ${rel}: importa un adaptador HTTP concreto; usa apiGateways o interfaces de puerto`,
      );
    }
  }
}

// Regla FE-GOV-02: src/lib/domain/ debe permanecer puro, sin acoplamiento a React, Next.js, Ant Design ni red.
for (const file of walkFiles(path.join(SRC_ROOT, "lib", "domain"))) {
  const content = fs.readFileSync(file, "utf8");
  const rel = path.relative(process.cwd(), file);
  if (/from\s+["'](react|next|antd|@ant-design|@stomp|@\/lib\/api)/.test(content)) {
    violations.push(
      `[FE-GOV-02] ${rel}: src/lib/domain/ debe mantenerse libre de dependencias de UI o red`,
    );
  }
}

if (violations.length > 0) {
  console.error("Violaciones de gobernanza arquitectónica del frontend:");
  for (const v of violations) {
    console.error(`  - ${v}`);
  }
  process.exit(1);
}

console.log("OK: Fitness functions de arquitectura del frontend en verde (FE-GOV-01, FE-GOV-02).");
