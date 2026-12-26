import Guard from '@/components/Guard';
import Board from './Board';

export const metadata = { title: 'Orders' };

export default function Page() {
  return (
    <Guard roles={['COOK', 'MANAGER']}>
      <Board />
    </Guard>
  );
}
