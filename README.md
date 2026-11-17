Hello everyone, this is Ishmaam! I am writing the readme by myself fully so that I can
keep great track of this project myself.

First of all, I would love to make it clear myself, I am trying to stay committed to this project- so I 
am writing the Readme with full dedication. Writing with AI is easy these days, yet I am choosing
to keep myself consistent into knowing what I am doing, why I am doing, which components I chose and
why- as you know- the architectural and system design decisions.

So please bear it with me!


### Day 1 (13. 11. 2026)

On Day 1, we have discussed the architecture design for this project, Restaurante.

First of all we are going with a very basic version for now with the following components- User, Order, Payment, MenuItem and
OrderItem. Now you may ask- where are customers? Where are managers? The thing is, the User will have 3 roles- Customers, 
Managers and Cook- for now.

And why MenuItem, and not Menu? See the idea is- we are only talking about one time of day meals here for now. As we upgrade
we might think of further times of day Menus.

And what's the deal with OrderItem, why separate OrderItem from Order? Well, as we can see- let's suppose that a customer bought some Burgers from us on 3rd October, 2026. Now what if we decide to increase the price of burgers the next month? If the Order takes reference from
the MenuItem, it may show the more recent price even though the customer bought it at last month's price! That's why we decided
to separate Order, OrderItem and MenuItem.

The ERD diagram (not really complete, just shows the idea) and the User Interaction Diagram is given below:

### ERD Diagram (not yet complete)
<br>
<img height="1000" alt="image" src="https://github.com/user-attachments/assets/f604cf2b-0efb-4b84-a37a-f4f2122e3910" />

As for our beginning, each User can place multiple orders but one Order belongs to only one User (for group ordering we will cater to next
versions). And each order can have multiple OrderItems, however each OrderItem must belong to exactly one Order. Each OrderItem references
to a specific MenuItem object. Order and Payment has a 1 to 1 relationship, even though we will plan to extend it for group ordering.

### Relationship between Users and MenuItems, Payment:
<br>

![ERD](https://drive.google.com/uc?export=view&id=1K9swfSNug_RDwLYculbVmQOKB9QAW1hw)

The workflow is: the User must be able to access (basically see and add to cart) the MenuItems, nothing more nothing less. The Cooks can
access too. But the managers have the privilege to create, access, update and delete the menu items. Change their statuses (stock availability, prices etc.)

On the other hand, the Users will initiate and complete their Payment, and the manager needs to confirm it. There lies no responsibility of the cooks here, at least for now.

### Relationship between Users and Order, OrderItems:
<br>

![UID](https://drive.google.com/uc?export=view&id=19UL5kh44Q3Ctek9oXYt8Y3Ui2SSf0hFW)

The workflow is: the Customer can place Orders, the Cook can change the status of those orders such as Preparing, Cooking, Served etc. The manager can simply access and see the order details. We did not yet put the statuses of the individual OrderItems in this version since that would be more advanced requirement for now.

The Order module can have more than one OrderItem to keep track of each individual OrderItem. Whereas one OrderItem belongs to exactly one Order.

So this was our first day: Planning the architecture before we begin coding


### Day 2 and 3 (14.11.2026 & 15.11.2026)

On Day 2 and 3, we started building the modules one by one. We started with our User module since this will be used in almost every other module.

Under Users/Entity folder, we have UserRole.java and User.java. First of all, we currently have three User Roles- Customer, Cook and Manager.
Accordingly we shaped our UserRole enum.

Then we went for the User entity. For now our User entity is very simple. Each user just has an auto-generated id, name, email, password and role (which references the enum UserRole).
