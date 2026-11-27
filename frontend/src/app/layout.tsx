import type { Metadata } from "next";
import { Geist, Geist_Mono } from "next/font/google";
import { AntdThemeProvider } from "@/components/providers/AntdThemeProvider";
import "./globals.css";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  title: "Plataforma de Juego de Cartas · MVP",
  description:
    "Sistema Digital de Juego de Cartas y Micro-Apuestas — Modalidades Clásica (4-3-3) y Apuntado (51 / 101)",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="es"
      className={`${geistSans.variable} ${geistMono.variable} h-full antialiased`}
    >
      <body className="min-h-full">
        <AntdThemeProvider>{children}</AntdThemeProvider>
      </body>
    </html>
  );
}
