import Guard from '@/components/Guard';
import MenuManager from './MenuManager';

export const metadata = { title: 'Menu items' };

export default function Page() {
  return (
    <Guard roles={['MANAGER']}>
      <MenuManager />
    </Guard>
  );
}
