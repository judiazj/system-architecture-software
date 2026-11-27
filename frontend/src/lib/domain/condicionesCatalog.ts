import type { CodigoCondicion, FaseCondicion } from "@/types";

export interface CondicionCatalogoItem {
  readonly codigo: CodigoCondicion;
  readonly nombre: string;
  readonly fase: FaseCondicion;
  readonly tokens: number;
  readonly admiteComodin: boolean;
  readonly descripcion: string;
}

export const CATALOGO_CONDICIONES: readonly CondicionCatalogoItem[] = [
  {
    codigo: "MAYOR",
    nombre: "Mayor",
    fase: "INICIAL",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Carta individual más alta de la mesa (sin comodines).",
  },
  {
    codigo: "MENOR",
    nombre: "Menor",
    fase: "INICIAL",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Carta individual más baja de la mesa (sin comodines).",
  },
  {
    codigo: "PAR_MAYOR",
    nombre: "Par Mayor",
    fase: "INICIAL",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Par del mismo valor más alto.",
  },
  {
    codigo: "PAR_MENOR",
    nombre: "Par Menor",
    fase: "INICIAL",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Par del mismo valor más bajo.",
  },
  {
    codigo: "AS_DIAMANTE_UNO",
    nombre: "As de Diamantes (1)",
    fase: "INICIAL",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Mostrar un As de Diamantes (A♦).",
  },
  {
    codigo: "AS_DIAMANTE_DOS",
    nombre: "As de Diamantes (2)",
    fase: "INICIAL",
    tokens: 2,
    admiteComodin: false,
    descripcion: "Mostrar los dos Ases de Diamantes (A♦ A♦).",
  },
  {
    codigo: "RETRATO",
    nombre: "Retrato (Gemela)",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Tener la gemela natural idéntica al Retrato.",
  },
  {
    codigo: "TERNA_RUSA",
    nombre: "Terna Rusa",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "3 cartas naturales del mismo valor y mismo color.",
  },
  {
    codigo: "CUARTA_CRUZADA",
    nombre: "Cuarta Cruzada",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "4 cartas del mismo valor, una de cada pinta (apila con Cuarta Normal).",
  },
  {
    codigo: "CUARTA_RUSA_ROJA",
    nombre: "Cuarta Rusa Roja",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "4 cartas naturales del mismo valor de color rojo (♦/♥).",
  },
  {
    codigo: "CUARTA_RUSA_NEGRA",
    nombre: "Cuarta Rusa Negra",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "4 cartas naturales del mismo valor de color negro (♠/♣).",
  },
  {
    codigo: "CUARTA_ESCALERA",
    nombre: "Cuarta de Escalera",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "4 cartas consecutivas naturales de la misma pinta.",
  },
  {
    codigo: "CUARTA_NORMAL",
    nombre: "Cuarta Normal",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Cuarta de mayor jerarquía según RD-30.",
  },
  {
    codigo: "QUINTA",
    nombre: "Quinta",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Agrupación válida de 5 cartas naturales.",
  },
  {
    codigo: "SEXTA",
    nombre: "Sexta",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Agrupación válida de 6 cartas naturales.",
  },
  {
    codigo: "SEPTIMA",
    nombre: "Séptima",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Agrupación válida de 7 cartas naturales.",
  },
  {
    codigo: "OCTAVA",
    nombre: "Octava",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: false,
    descripcion: "Agrupación válida de 8 cartas naturales.",
  },
  {
    codigo: "NOVENA",
    nombre: "Novena",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: true,
    descripcion: "Agrupación de 9 cartas (admite comodines).",
  },
  {
    codigo: "DECIMA",
    nombre: "Décima",
    fase: "DESARROLLO",
    tokens: 1,
    admiteComodin: true,
    descripcion: "Agrupación de 10 cartas (admite comodines).",
  },
  {
    codigo: "CIERRE_PERFECTO",
    nombre: "Cierre Perfecto",
    fase: "CIERRE",
    tokens: 2,
    admiteComodin: true,
    descripcion: "Adjudicada automáticamente al cerrar con sobrante 0.",
  },
  {
    codigo: "CIERRE_EMPINTADO",
    nombre: "Cierre Empintado",
    fase: "CIERRE",
    tokens: 3,
    admiteComodin: true,
    descripcion: "Adjudicada automáticamente al cerrar con 10 cartas de la misma pinta.",
  },
];

export const CONDICIONES_RECLAMABLES = CATALOGO_CONDICIONES.filter((c) => c.fase !== "CIERRE");

export function buscarCondicionMeta(codigo: string): CondicionCatalogoItem | undefined {
  return CATALOGO_CONDICIONES.find((item) => item.codigo === codigo);
}
