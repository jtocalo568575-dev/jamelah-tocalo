# Cuddle Corner Pet Shop System (Console Version)

## CS 26 – Exam 2 Technical Documentation

## 1. Program Overview

Cuddle Corner is a Python console program for a small pet shop. It keeps pets, products, users, orders, and adoption requests in memory, lets users log in by role (admin, staff, customer), processes purchases and adoption requests, tracks low stock, and saves all records to a JSON text file.

The program is a console adaptation of the Cuddle Corner project from a previous subject, which used PyQt6 and MySQL. The same workflow was reduced to a console flow so that the program demonstrates Python collections, reusable functions, file handling, and exception handling.

## 2. Problem Description

A pet shop that records pets, stock, sales, and adoption applications on paper has trouble tracking what is still available, which products are running low, and which customers have pending requests. The program stores this data in structured collections and saves it to a file.

- **Input:** username and password, menu choices, item IDs, quantities, and pet or product details.
- **Processing:** authenticate users by role, validate entries, update stock and pet status, and compute price × quantity.
- **Output:** pet and product lists, cart totals, order confirmation, adoption request status, low-stock alerts, and a saved data file.

## 3. Objectives

1. Store pets, products, users, orders, and adoption requests using Python collections.
2. Provide separate console menus for admin, staff, and customer roles.
3. Process purchases that compute totals and update stock and pet status.
4. Manage adoption requests from submission to approval or rejection.
5. Save and load records from a JSON text file.
6. Handle invalid input, unavailable items, and missing or damaged files gracefully.

## 4. Program Requirements and Features

| Role | Features |
|---|---|
| Customer | View pets and products, add to cart, view cart, checkout, request adoption, view own adoption requests |
| Staff | View products, add product, low-stock alert, view orders |
| Admin | View pets, add pet, review adoption requests (approve or reject) |

Default accounts (for testing): `admin / admin123`, `staff / staff123`, `customer / cust123`.

Assumptions: usernames are unique; prices, quantities, and ages are nonnegative; each pet is a single unit that can be sold or adopted once. The file format is JSON, handled by the standard-library `json` module. Passwords are stored as plain text for demonstration only; a real system would store hashed passwords.

## 5. Program Structure

The whole program is in one file, `main.py`, divided into three labeled sections. When it saves, it creates `cuddle_corner.json` in the same folder.

| Section | Functions | Purpose |
|---|---|---|
| Data storage | `default_data`, `save_data`, `load_data` | Sample data and JSON file operations |
| Business logic | `authenticate`, `next_id`, `find_by_id`, `add_pet`, `add_product`, `low_stock`, `add_to_cart`, `cart_total`, `checkout`, `create_adoption_request`, `update_adoption_status` | Validation, cart, checkout, and adoption rules (no `input()` or `print()`) |
| Console menus | `read_int`, `show_pets`, `show_products`, `show_cart`, `customer_menu`, `staff_menu`, `admin_menu`, `main` | Menus, user input, and program flow |

Imports used:

```python
import json
from datetime import datetime
```

Keeping business logic separate from the menus mirrors the original project, where model classes (`CartModel`, `OrderModel`, `AdoptionModel`, `PetModel`, `ProductModel`, `UserModel`) were separate from the interface.

## 6. Data Structures Used

**Dictionary of lists.** All records are held in one dictionary, with one list per record type, because items are added and changed during execution.

```python
data = {"users": [...], "pets": [...], "products": [...],
        "orders": [], "adoptions": []}
```

**Dictionary (single record).** Each record is a dictionary so fields are accessed by name.

```python
pet = {"id": 1, "name": "Buddy", "species": "Dog", "breed": "Labrador",
       "age": 2, "price": 8000.0, "status": "Available"}
```

**List (cart).** The customer's cart is a list of dictionaries that is cleared after checkout.

```python
cart = [{"type": "product", "id": 1, "name": "Dog Food 1kg", "price": 250.0,
         "quantity": 2}]
```

**Tuple.** A tuple holds the fixed set of valid adoption decisions, since these values never change while the program runs.

```python
if status not in ("Approved", "Rejected"):
    raise ValueError("Status must be Approved or Rejected")
```

## 7. Functions and Responsibilities

| Function | Parameters | Returns | Responsibility |
|---|---|---|---|
| `authenticate` | users, username, password | user dict or None | Checks credentials and active status |
| `next_id` | records | int | Gives the next unused ID |
| `find_by_id` | records, record_id | dict or None | Finds one record by its ID |
| `add_pet` | pets, name, species, breed, age, price | dict | Validates and adds a pet |
| `add_product` | products, name, category, price, quantity, reorder_level | dict | Validates and adds a product |
| `low_stock` | products | list | Returns products at or below reorder level |
| `add_to_cart` | cart, data, item_type, item_id, quantity | None | Validates stock or availability, then adds or merges a cart line |
| `cart_total` | cart | float | Sums price × quantity |
| `checkout` | data, cart, customer_id, payment_method | order dict | Deducts stock, marks pets Sold, records the order, clears the cart |
| `create_adoption_request` | data, customer_id, pet_id, notes | dict | Creates a Pending request |
| `update_adoption_status` | data, request_id, status | None | Approves or rejects; approval marks the pet Adopted |
| `save_data` / `load_data` | data / filename | None / dict | Writes and reads the JSON file |

**Example: cart total**

```python
def cart_total(cart):
    return sum(line["price"] * line["quantity"] for line in cart)
```

**Example: add to cart (product branch, simplified)**

```python
def add_to_cart(cart, data, item_type, item_id, quantity=1):
    if item_type == "product":
        product = find_by_id(data["products"], item_id)
        if product is None:
            raise ValueError("Product not found")
        if quantity > product["quantity"]:
            raise ValueError("Not enough stock")
        ...
```

These functions are adapted from the original project's models: `CartModel.add_to_cart` and `OrderModel.create_order` became `add_to_cart` and `checkout`, and `AdoptionModel.update_adoption_status` became `update_adoption_status`. SQL queries were replaced by list and dictionary operations.

## 8. File Handling Procedures

The program uses `json` to save the whole data dictionary in a readable text format. The `with` statement closes the file automatically.

```python
def save_data(data, filename="cuddle_corner.json"):
    with open(filename, "w", encoding="utf-8") as file:
        json.dump(data, file, indent=2)


def load_data(filename="cuddle_corner.json"):
    try:
        with open(filename, "r", encoding="utf-8") as file:
            data = json.load(file)
        if not isinstance(data, dict):
            raise ValueError("Data file must contain an object")
        return data
    except FileNotFoundError:
        return default_data()
```

- Write mode (`w`) creates or replaces the data file after every successful change (checkout, add product, add pet, adoption request or decision).
- Read mode (`r`) loads existing records when the program starts.
- If the file is missing, the program starts with built-in sample data.
- Malformed JSON raises `json.JSONDecodeError`, which `main()` catches and reports before stopping, so damaged data is never silently replaced.

## 9. Error Handling

Each menu action runs inside a `try` block so invalid input returns the user to the menu instead of crashing the program.

```python
try:
    kind = read_int("Add (1) Product or (2) Pet: ")
    item_id = read_int("Item ID: ")
    ...
except ValueError as error:
    print("Invalid entry:", error)
```

A `ValueError` can come from converting text with `int()` or `float()`, or from the validation functions (not enough stock, pet unavailable, duplicate request, empty cart). A missing data file is handled by `load_data()`. No unrestricted `except:` block is used, so unexpected errors are not hidden.

## 10. Console Program Flow and Sample Output

Menus are shortened where they repeat.

### Step 1 – Login (failed, then successful)

```text
=== CUDDLE CORNER PET SHOP ===

Username (or 'exit'): customer
Password: wrong
Login failed. Check your username and password.

Username (or 'exit'): customer
Password: cust123

Welcome, Customer (customer)!
```

### Step 2 – Browsing pets and products

```text
Choose: 1

--- Pets ---
[1] Buddy | Dog (Labrador) | 2 yr | PHP 8000.00 | Available
[2] Mimi | Cat (Persian) | 1 yr | PHP 6500.00 | Available

Choose: 2

--- Products ---
[1] Dog Food 1kg | Food | PHP 250.00 | Stock: 20
[2] Cat Toy Ball | Toys | PHP 75.00 | Stock: 4
```

### Step 3 – Add to cart (including an invalid entry)

```text
Choose: 3
Add (1) Product or (2) Pet: 1
Item ID: 1
Quantity: 2
Added to cart.

Choose: 3
Add (1) Product or (2) Pet: 2
Item ID: 1
Added to cart.

Choose: 3
Add (1) Product or (2) Pet: abc
Invalid entry: invalid literal for int() with base 10: 'abc'
```

### Step 4 – View cart and checkout

```text
Choose: 4

--- Your Cart ---
Dog Food 1kg x2 = PHP 500.00
Buddy x1 = PHP 8000.00
TOTAL: PHP 8500.00

Choose: 5

--- Your Cart ---
Dog Food 1kg x2 = PHP 500.00
Buddy x1 = PHP 8000.00
TOTAL: PHP 8500.00
Order #1 placed. Total paid: PHP 8500.00
```

### Step 5 – Adoption request

```text
Choose: 6
Pet ID to adopt: 2
Notes: I have a big yard
Adoption request submitted (Pending).

Choose: 7

--- My Adoption Requests ---
Request #1 | Mimi | Pending
```

### Step 6 – Admin reviews the request

```text
Username (or 'exit'): admin
Password: admin123

Welcome, Admin (admin)!

Choose: 3

--- Pending Adoption Requests ---
Request #1 | Mimi | Customer 3 | I have a big yard
Request ID to process (0 to cancel): 1
(A)pprove or (R)eject: A
Request updated.
```

### Step 7 – Staff checks stock and orders

```text
Welcome, Staff (staff)!

Choose: 3

--- Low Stock ---
Cat Toy Ball: 4 left (reorder at 5)

Choose: 4

--- Orders ---
Order #1 | Customer 3 | PHP 8500.00 | 2026-11-17 23:36
```

### Step 8 – Exit

```text
Username (or 'exit'): exit
Goodbye!
```

## 11. Testing, Debugging, and Results

Results were observed by running the functions with the starting sample data.

| Test ID | Scenario | Input | Expected result | Actual result | Status |
|---|---|---|---|---|---|
| T01 | Valid login | admin / admin123 | User returned (role admin) | admin | Pass |
| T02 | Wrong password | admin / x | None | None | Pass |
| T03 | Add valid pet | Rex, Dog, Husky, 3, 9000 | Pet added with new ID | ID 3 | Pass |
| T04 | Negative age | age -1 | ValueError | Age and price must be nonnegative | Pass |
| T05 | Cart total | 2 × Dog Food (250) | 500.0 | 500.0 | Pass |
| T06 | Quantity over stock | 99 × Cat Toy Ball | ValueError | Not enough stock | Pass |
| T07 | Same pet added twice | Pet 1 twice | ValueError | Pet is already in your cart | Pass |
| T08 | Checkout empty cart | [] | ValueError | Cart is empty | Pass |
| T09 | Checkout updates records | 2 Dog Food + Buddy | Total 8500, stock 18, Buddy Sold | (8500.0, 18, 'Sold') | Pass |
| T10 | Adopt a sold pet | Pet 1 | ValueError | Pet is not available for adoption | Pass |
| T11 | Valid adoption request | Pet 2 | Status Pending | Pending | Pass |
| T12 | Duplicate pending request | Pet 2 again | ValueError | You already have a pending request for this pet | Pass |
| T13 | Approve request | Request 1 | Pet becomes Adopted | Adopted | Pass |
| T14 | Process request twice | Request 1 again | ValueError | Request was already processed | Pass |
| T15 | Low-stock check | Default products | Cat Toy Ball listed | ['Cat Toy Ball'] | Pass |
| T16 | Missing data file | nope.json | Default data loaded | First pet is Buddy | Pass |
| T17 | Non-numeric quantity | "abc" to `int()` | ValueError | invalid literal for int()... | Pass |
| T18 | Malformed JSON file | `{broken` | JSONDecodeError | Expecting property name... | Pass |

### Debugging Example 1: Duplicate function in the original project

**Defect:** `AdoptionModel` defined `create_adoption_request` twice. In Python the second definition silently replaces the first, so the earlier version could never run.

**Why it mattered:** two versions of the same function make it unclear which behavior is intended and can hide mistakes.

**Correction:** the console version has a single `create_adoption_request` that always sets the status to Pending and also rejects unavailable pets and duplicate pending requests.

**Verification:** tests T10, T11, and T12.

### Debugging Example 2: Code style problems reported by the editor

The online Python editor's Problems panel reported four style issues. None stopped the program from running, but all were corrected.

| Code | Problem | Fix |
|---|---|---|
| E741 | Variable named `l` in `add_to_cart` is easily confused with 1 or I | Renamed to `line` |
| E501 (two lines) | Two lines in `default_data()` were longer than 120 characters | Split each record across two lines |
| W292 | File did not end with a newline | Added a newline at the end of the file |

**Verification:** after the fixes, no line exceeds 120 characters, the file ends with a newline, and a full test session (customer, admin, and staff flows) still produces the same output.

## 12. Conclusion

The Cuddle Corner Pet Shop Management System shows how Python lists, dictionaries, tuples, functions, modules, file handling, and exception handling work together in a larger application. Splitting the code into models and interface modules keeps it organized, and validation prevents common entry mistakes. Possible improvements include online payment, email or SMS notifications, advanced sales analytics, and support for multiple store locations.
