# SmartCart (Java Swing)

## Requirements
- JDK 17 or newer
- Visual Studio Code
- Extension Pack for Java (Microsoft)

## Run in VS Code
1. Extract the ZIP file.
2. Open the `SmartCart` folder in VS Code.
3. Open `SmartCart.java`.
4. Click **Run** above the `main` method, or use the terminal:
   - Windows: `javac SmartCart.java` then `java SmartCart`
   - macOS/Linux: `javac SmartCart.java` then `java SmartCart`

## Included features
- Sign up and login
- Local account storage using salted PBKDF2 password hashes
- Product catalog with search and category filters
- Shopping cart
- Budget recommendation using 0/1 Knapsack
- Settings menu
- Black and orange Java Swing interface

## Notes
- This is a local classroom/demo application. Accounts are stored in
  `~/.smartcart-users.txt` in your computer's home folder.
- The catalog is sample data in `loadProducts()`. Edit that method to add,
  remove, or change products.
- Product value scores are sample values used by the Knapsack algorithm.
- This version does not use MySQL or an online store database.
