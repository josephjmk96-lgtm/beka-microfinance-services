import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Beka Microfinance Services",
  description: "Microfinance operations and loan management",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="en"><body>{children}</body></html>;
}
