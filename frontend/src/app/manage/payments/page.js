import Guard from '@/components/Guard';
import Payments from './Payments';

export const metadata = { title: 'Payments' };

export default function Page() {
  return (
    <Guard roles={['MANAGER']}>
      <Payments />
    </Guard>
  );
}
