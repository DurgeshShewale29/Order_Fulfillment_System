import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ProductService, Product } from '../../services/product.service';
import { CategoryService, Category } from '../../services/category.service';
import { AuthService } from '../../services/auth.service';
import { FormDialogComponent, FormDialogData, FormField } from '../shared/form-dialog/form-dialog.component';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatPaginatorModule],
  templateUrl: './product-list.component.html',
  styleUrls: ['../customer-list/customer-list.component.scss']
})
export class ProductListComponent implements OnInit {
  displayedColumns: string[] = ['id', 'sku', 'name', 'category', 'price', 'active', 'actions'];
  products: Product[] = [];
  categories: Category[] = [];

  pageIndex = 0;
  pageSize = 10;
  totalProducts = 0;

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService,
    private authService: AuthService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadCategories();
    this.loadProducts();
  }

  /** The backend only lets ADMIN create or edit products. */
  get canManage(): boolean {
    return this.authService.isAdmin();
  }

  loadProducts() {
    this.productService.getProducts(this.pageIndex, this.pageSize).subscribe({
      next: (page: any) => {
        this.products = page.content;
        this.totalProducts = page.totalElements;
      },
      error: (err: any) => console.error('Failed to load products', err)
    });
  }

  loadCategories() {
    this.categoryService.getCategories().subscribe({
      next: (data) => this.categories = data,
      error: (err) => console.error('Failed to load categories', err)
    });
  }

  onPage(event: PageEvent) {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadProducts();
  }

  private fields(): FormField[] {
    return [
      { key: 'sku', label: 'SKU', required: true, maxLength: 255 },
      { key: 'name', label: 'Name', required: true, maxLength: 255 },
      { key: 'description', label: 'Description', type: 'textarea', maxLength: 255 },
      { key: 'price', label: 'Price', type: 'number', required: true, min: 0.01, step: 0.01 },
      {
        key: 'categoryId',
        label: 'Category',
        type: 'select',
        required: true,
        options: this.categories.map(c => ({ label: c.name, value: c.id }))
      },
      { key: 'active', label: 'Active (shown to customers and available to order)', type: 'checkbox' }
    ];
  }

  /** Opens the form to add a product, or to edit the given one. */
  openForm(product?: Product) {
    // Every product needs a category, so there is nothing useful to show without one.
    if (this.categories.length === 0) {
      this.snackBar.open('Create a category before adding products.', 'Close', { duration: 4000 });
      return;
    }

    const data: FormDialogData = {
      title: product ? `Edit ${product.name}` : 'Add product',
      submitLabel: product ? 'Save changes' : 'Create product',
      fields: this.fields(),
      value: product ? { ...product } : { active: true },
      save: value => product ? this.productService.updateProduct(product.id, value) : this.productService.createProduct(value)
    };

    this.dialog
      .open(FormDialogComponent, { width: '480px', data })
      .afterClosed()
      .subscribe(saved => {
        if (!saved) return;
        this.snackBar.open(product ? 'Product updated' : 'Product created', 'Close', { duration: 3000 });
        this.loadProducts();
      });
  }
}
