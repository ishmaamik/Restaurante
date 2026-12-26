import Guard from '@/components/Guard';
import MyOrders from './MyOrders';

export const metadata = { title: 'My orders' };

export default function Page() {
  return (
    <Guard roles={['CUSTOMER']}>
      <MyOrders />
    </Guard>
  );
}
