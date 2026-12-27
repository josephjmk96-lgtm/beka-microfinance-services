"use client";
import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { authClient } from "@/lib/auth/client";

export default function SignInPage() {
  const router = useRouter();
  const [email,setEmail] = useState("");
  const [password,setPassword] = useState("");
  const [error,setError] = useState("");
  const [busy,setBusy] = useState(false);
  async function submit(e: React.FormEvent) {
    e.preventDefault(); setBusy(true); setError("");
    try {
      const result = await authClient.signIn.email({ email, password });
      if (result.error) throw new Error(result.error.message || "Unable to sign in");
      router.push("/dashboard"); router.refresh();
    } catch (err) { setError(err instanceof Error ? err.message : "Sign in failed"); }
    finally { setBusy(false); }
  }
  return <main className="auth-wrap"><section className="auth-brand"><div className="brand"><div className="brand-mark">B</div><div><div className="brand-name">BEKA MICROFINANCE</div><div className="brand-sub">SERVICES MANAGEMENT</div></div></div><h1>Manage lending with clarity and confidence.</h1><p>A secure workspace for borrowers, loans, guarantors, collateral and repayments.</p></section><section className="auth-form"><span className="eyebrow">OWNER ACCESS</span><h2>Welcome back</h2><p className="muted">Sign in to your Beka workspace.</p><form onSubmit={submit}><div className="field"><label>Email address</label><input type="email" required value={email} onChange={e=>setEmail(e.target.value)} placeholder="owner@example.com"/></div><div className="field"><label>Password</label><input type="password" required value={password} onChange={e=>setPassword(e.target.value)} placeholder="Your password"/></div>{error&&<p className="error">{error}</p>}<button className="btn" style={{width:"100%",padding:13}} disabled={busy}>{busy?"Signing in…":"Sign in"}</button></form><p className="muted" style={{marginTop:20}}>First time? <Link href="/auth/sign-up">Create the owner account</Link></p></section></main>;
}
