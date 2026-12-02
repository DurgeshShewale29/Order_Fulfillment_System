import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { testProviders } from '../../../testing/test-providers';
import { OrderCreateComponent } from './order-create.component';
import { OrderService } from '../../services/order.service';
import { CustomerService } from '../../services/customer.service';
import { ProductService } from '../../services/product.service';
import { of } from 'rxjs';

describe('OrderCreateComponent Form Validation', () => {
  let component: OrderCreateComponent;
  let fixture: ComponentFixture<OrderCreateComponent>;

  beforeEach(async () => {
    const mockCustomerService = { getAllCustomers: jasmine.createSpy().and.returnValue(of([])) };
    const mockProductService = { getProducts: jasmine.createSpy().and.returnValue(of({ content: [] })) };
    const mockOrderService = { createOrder: jasmine.createSpy() };

    await TestBed.configureTestingModule({
      imports: [ReactiveFormsModule, OrderCreateComponent],
      providers: [
        ...testProviders,
        { provide: CustomerService, useValue: mockCustomerService },
        { provide: ProductService, useValue: mockProductService },
        { provide: OrderService, useValue: mockOrderService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(OrderCreateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should invalidate form when empty', () => {
    expect(component.orderForm.valid).toBeFalsy();
  });

  it('should validate form when all required fields are filled', () => {
    component.orderForm.patchValue({
      customerId: 1,
      shippingAddress: '123 Main St'
    });
    
    // items array has 1 default item, fill it
    component.items.at(0).patchValue({
      productId: 10,
      quantity: 5
    });

    expect(component.orderForm.valid).toBeTruthy();
  });

  it('should invalidate when quantity is less than 1', () => {
    component.orderForm.patchValue({
      customerId: 1,
      shippingAddress: '123 Main St'
    });
    
    component.items.at(0).patchValue({
      productId: 10,
      quantity: 0
    });

    expect(component.orderForm.valid).toBeFalsy();
  });
});
