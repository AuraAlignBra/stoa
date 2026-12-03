import type { Metadata } from 'next'
import './globals.css'
export const metadata:Metadata={title:'BOE Black Forge | Venture Command',description:'Evidence-led venture building: discover opportunities, validate demand, acquire customers and compound owned assets.'}
export default function RootLayout({children}:{children:React.ReactNode}){return <html lang="en"><body className="antialiased">{children}</body></html>}
