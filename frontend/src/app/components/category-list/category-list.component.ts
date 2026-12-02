import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CategoryService, Category } from '../../services/category.service';
import { AuthService } from '../../services/auth.service';
import { FormDialogComponent, FormDialogData, FormField } from '../shared/form-dialog/form-dialog.component';

@Component({
  selector: 'app-category-list',
  standalone: true,
  imports: [CommonModule, MatTableModule],
  templateUrl: './category-list.component.html',
  styleUrls: ['../customer-list/customer-list.component.scss']
})
export class CategoryListComponent implements OnInit {
  displayedColumns: string[] = ['id', 'name', 'description', 'actions'];
  categories: Category[] = [];

  private fields: FormField[] = [
    { key: 'name', label: 'Name', required: true, maxLength: 255 },
    { key: 'description', label: 'Description', type: 'textarea', maxLength: 255 }
  ];

  constructor(
    private categoryService: CategoryService,
    private authService: AuthService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadCategories();
  }

  /** The backend only lets ADMIN create or edit categories. */
  get canManage(): boolean {
    return this.authService.isAdmin();
  }

  loadCategories() {
    this.categoryService.getCategories().subscribe({
      next: (data: any) => this.categories = data,
      error: (err: any) => console.error('Failed to load categories', err)
    });
  }

  /** Opens the form to add a category, or to edit the given one. */
  openForm(category?: Category) {
    const data: FormDialogData = {
      title: category ? `Edit ${category.name}` : 'Add category',
      submitLabel: category ? 'Save changes' : 'Create category',
      fields: this.fields,
      value: category ? { ...category } : undefined,
      save: value => category ? this.categoryService.updateCategory(category.id, value) : this.categoryService.createCategory(value)
    };

    this.dialog
      .open(FormDialogComponent, { width: '480px', data })
      .afterClosed()
      .subscribe(saved => {
        if (!saved) return;
        this.snackBar.open(category ? 'Category updated' : 'Category created', 'Close', { duration: 3000 });
        this.loadCategories();
      });
  }
}
