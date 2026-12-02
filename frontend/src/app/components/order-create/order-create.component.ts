import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, FormArray, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { OrderService } from '../../services/order.service';
import { CustomerService, Customer } from '../../services/customer.service';
import { ProductService, Product } from '../../services/product.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-order-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './order-create.component.html',
  styleUrls: ['./order-create.component.scss']
})
export class OrderCreateComponent implements OnInit {
  orderForm: FormGroup;
  customers: Customer[] = [];
  products: Product[] = [];
  isSubmitting = false;

  /** Set for CUSTOMER accounts: they always order as their own linked customer record. */
  ownCustomer: Customer | null = null;
  ownCustomerLoading = false;

  constructor(
    private fb: FormBuilder,
    private orderService: OrderService,
    private customerService: CustomerService,
    private productService: ProductService,
    private authService: AuthService,
    private router: Router
  ) {
    this.orderForm = this.fb.group({
      customerId: ['', Validators.required],
      shippingAddress: ['', Validators.required],
      items: this.fb.array([this.createItemFormGroup()])
    });
  }

  get isCustomer(): boolean {
    return this.authService.isCustomer();
  }

  ngOnInit() {
    if (this.isCustomer) {
      this.ownCustomerLoading = true;
      this.customerService.getMyCustomer().subscribe({
        next: (customer) => {
          this.ownCustomer = customer;
          this.ownCustomerLoading = false;
          this.orderForm.patchValue({ customerId: customer.id });
        },
        error: () => {
          this.ownCustomer = null;
          this.ownCustomerLoading = false;
        }
      });
    } else {
      this.customerService.getAllCustomers().subscribe((data: any) => this.customers = data.content ? data.content : data);
    }
    // Only products that can actually be ordered; 100 is the API's maximum page size.
    this.productService.getProducts(0, 100, undefined, true).subscribe((data: any) => this.products = data.content ? data.content : data);
  }

  get items(): FormArray {
    return this.orderForm.get('items') as FormArray;
  }

  createItemFormGroup(): FormGroup {
    return this.fb.group({
      productId: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]]
    });
  }

  addItem() {
    this.items.push(this.createItemFormGroup());
  }

  removeItem(index: number) {
    this.items.removeAt(index);
  }

  onSubmit() {
    if (this.orderForm.valid) {
      this.isSubmitting = true;
      this.orderService.createOrder(this.orderForm.value).subscribe({
        next: () => {
          this.router.navigate(['/orders']);
        },
        error: (err) => {
          // The error interceptor already shows the server's message in a snackbar.
          this.isSubmitting = false;
          console.error(err);
        }
      });
    }
  }
}
