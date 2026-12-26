import { Fraunces, Inter } from 'next/font/google';
import AppShell from '@/components/AppShell';
import './globals.css';

const serif = Fraunces({ subsets: ['latin'], variable: '--font-fraunces', style: ['normal', 'italic'] });
const sans = Inter({ subsets: ['latin'], variable: '--font-inter' });

export const metadata = {
  title: { default: 'Restaurante', template: '%s · Restaurante' },
  description: 'Order from your table and follow it to the kitchen and back.',
};

export default function RootLayout({ children }) {
  return (
    <html lang="en" className={`${serif.variable} ${sans.variable}`}>
      <body>
        <AppShell>{children}</AppShell>
      </body>
    </html>
  );
}
