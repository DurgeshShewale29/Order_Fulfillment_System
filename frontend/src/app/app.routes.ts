import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { InventoryComponent } from './components/inventory/inventory.component';
import { OrdersComponent } from './components/orders/orders.component';
import { OrderCreateComponent } from './components/order-create/order-create.component';
import { ProductListComponent } from './components/product-list/product-list.component';
import { CustomerListComponent } from './components/customer-list/customer-list.component';
import { WarehouseListComponent } from './components/warehouse-list/warehouse-list.component';
import { CategoryListComponent } from './components/category-list/category-list.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard], data: { roles: ['ADMIN', 'STAFF'] } },
  { path: 'inventory', component: InventoryComponent, canActivate: [authGuard], data: { roles: ['ADMIN', 'STAFF'] } },
  { path: 'orders', component: OrdersComponent, canActivate: [authGuard] },
  { path: 'orders/create', component: OrderCreateComponent, canActivate: [authGuard] },
  { path: 'products', component: ProductListComponent, canActivate: [authGuard] },
  { path: 'customers', component: CustomerListComponent, canActivate: [authGuard], data: { roles: ['ADMIN', 'STAFF'] } },
  { path: 'warehouses', component: WarehouseListComponent, canActivate: [authGuard], data: { roles: ['ADMIN', 'STAFF'] } },
  { path: 'categories', component: CategoryListComponent, canActivate: [authGuard], data: { roles: ['ADMIN', 'STAFF'] } },
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/dashboard' }
];
