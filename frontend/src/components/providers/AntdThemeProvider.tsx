"use client";

import type { ReactNode } from "react";
import { AntdRegistry } from "@ant-design/nextjs-registry";
import { App as AntdApp, ConfigProvider } from "antd";
import esES from "antd/locale/es_ES";

interface AntdThemeProviderProps {
  readonly children: ReactNode;
}

export function AntdThemeProvider({ children }: AntdThemeProviderProps) {
  return (
    <AntdRegistry>
      <ConfigProvider
        locale={esES}
        theme={{
          token: {
            colorPrimary: "#0f766e",
            colorSuccess: "#15803d",
            colorWarning: "#d97706",
            colorError: "#dc2626",
            colorInfo: "#0284c7",
            colorBgLayout: "#f3f6f5",
            borderRadius: 10,
            fontFamily: "var(--font-geist-sans), -apple-system, BlinkMacSystemFont, sans-serif",
          },
          components: {
            Layout: {
              headerBg: "#0b2e2a",
              headerHeight: 64,
            },
            Card: {
              borderRadiusLG: 14,
            },
            Button: {
              borderRadius: 8,
              fontWeight: 500,
            },
          },
        }}
      >
        <AntdApp>{children}</AntdApp>
      </ConfigProvider>
    </AntdRegistry>
  );
}
