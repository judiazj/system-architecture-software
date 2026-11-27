import { Suspense } from "react";
import { Skeleton } from "antd";
import { MesaArenaClient } from "@/components/table/MesaArenaClient";

export default function MesaPage() {
  return (
    <Suspense
      fallback={
        <div style={{ padding: 32, maxWidth: 1200, margin: "0 auto" }}>
          <Skeleton active paragraph={{ rows: 10 }} />
        </div>
      }
    >
      <MesaArenaClient />
    </Suspense>
  );
}
