    import javax.swing.*;
    import javax.swing.border.*;
    import java.awt.*;
    import java.io.*;
    import java.nio.file.*;
    import java.security.*;
    import java.util.*;
    import java.util.List;
    import javax.crypto.SecretKeyFactory;
    import javax.crypto.spec.PBEKeySpec;
    import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

    /*
    * SmartCart - Java Swing shopping application
    * Java 17+, no external libraries required.
    * Demo products are stored in this file. User accounts are stored locally
    * in the user's home directory with PBKDF2 password hashes.
    */
    public class SmartCart {



        
// SMARTCART - WARM MODERN COLOR THEME

private static final Color BG =
    new Color(247, 243, 235);       // Warm cream

private static final Color PANEL =
    new Color(255, 255, 255);       // White cards

private static final Color PANEL2 =
    new Color(233, 225, 213);       // Soft beige

private static final Color ORANGE =
    new Color(255, 132, 44);        // Brand orange

private static final Color WHITE =
    new Color(37, 54, 74);          // Navy text

private static final Color MUTED =
    new Color(105, 116, 128);      // Secondary text

private static final Color NAVY =
    new Color(37, 54, 74);          // Sidebar

private static final Color BORDER =
    new Color(222, 213, 199);       // Soft borders

private static final Color GREEN =
    new Color(35, 122, 73);         // Available stock





        private static final Path ACCOUNT_FILE =
                Paths.get(System.getProperty("user.home"), ".smartcart-users.txt");

        private final JFrame frame = new JFrame("SmartCart | Smart Shopping");
        private String currentUser;

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "Admin123";

    private boolean isAdmin() {
        return currentUser != null
                && currentUser.equalsIgnoreCase(ADMIN_USERNAME);
    }

        private JPanel content;
    private JTextField searchField;
    private JTextField budgetField;

    private JTextField minPriceField;
    private JTextField maxPriceField;
        private final List<Product> products = new ArrayList<>();
        private final List<Product> cart = new ArrayList<>();

        // Tracks which recommendation each cart item belongs to
private final List<String> cartRecommendationGroups =
        new ArrayList<>();

// Automatically numbers each accepted recommendation
private int nextRecommendationNumber = 1;



        private final List<Order> orders = new ArrayList<>();
        private final List<Message> messages = new ArrayList<>();

    private static final Path PRODUCT_FILE =
        Paths.get(System.getProperty("user.home"),
        ".smartcart-products.dat");

    private static final Path MESSAGE_FILE =
        Paths.get(System.getProperty("user.home"),
        ".smartcart-messages.dat");

    private int nextOrderNumber = 1001;
        private String selectedCategory = "All";

    


    static class Product implements Serializable {

        String name, category, image;
        String seller;
        String status;

        double price;
        int value;
        int stock;

        Product(String name, String category, double price,
                int value, String image) {

            this.name = name;
            this.category = category;
            this.price = price;
            this.value = value;
            this.image = image;

            this.seller = "admin";
            this.status = "APPROVED";
        }
    }
    static class Message implements Serializable {

        String sender;
        String receiver;
        String message;
        String date;

        Message(String sender, String receiver, String message) {

            this.sender = sender;
            this.receiver = receiver;
            this.message = message;

            this.date = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter
                    .ofPattern("MMM dd, yyyy HH:mm"));
        }
    }
    static class Order {
        int orderId;
        String username;
        String items;
        double total;
        String paymentMethod;
        String contactNumber;
        String orderDate;
        String status;

        Order(int orderId, String username, String items,
            double total, String paymentMethod,
            String contactNumber) {

            this.orderId = orderId;
            this.username = username;
            this.items = items;
            this.total = total;
            this.paymentMethod = paymentMethod;
            this.contactNumber = contactNumber;

            this.orderDate = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter
                    .ofPattern("MMM dd, yyyy HH:mm"));

            this.status = "Order Placed";
        }
    }

        public SmartCart() {
            loadProducts();
            loadMessages();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1120, 760);
            frame.setMinimumSize(new Dimension(900, 620));
            frame.setLocationRelativeTo(null);
            showLogin();
        }

    
    private void loadProducts() {

        

    if (Files.exists(PRODUCT_FILE)) {
        try (ObjectInputStream input =
                new ObjectInputStream(
                    Files.newInputStream(PRODUCT_FILE))) {

            List<Product> saved =
                (List<Product>) input.readObject();

            products.clear();
            products.addAll(saved);
            return;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                "Could not load saved products: "
                + ex.getMessage());
        }
    }

    // Keep your existing demo product code below this line.

        // ELECTRONICS
        products.add(new Product("Wireless Earbuds", "Electronics", 299, 8, "🎧"));
        products.add(new Product("Bluetooth Speaker", "Electronics", 399, 8, "🔊"));
        products.add(new Product("USB-C Cable", "Electronics", 79, 3, "🔌"));
        products.add(new Product("Power Bank 10000mAh", "Electronics", 499, 9, "🔋"));
        products.add(new Product("Wired Headphones", "Electronics", 149, 5, "🎧"));
        products.add(new Product("Wireless Mouse", "Electronics", 199, 7, "🖱️"));
        products.add(new Product("Phone Stand", "Electronics", 89, 4, "📱"));
        products.add(new Product("Mini Keyboard", "Electronics", 299, 7, "⌨️"));
        products.add(new Product("LED Ring Light", "Electronics", 249, 6, "💡"));

        // SCHOOL SUPPLIES
        products.add(new Product("Notebook", "School", 35, 3, "📓"));
        products.add(new Product("Ballpen Set", "School", 45, 4, "🖊️"));
        products.add(new Product("Highlighter Set", "School", 69, 5, "🖍️"));
        products.add(new Product("School Backpack", "School", 399, 8, "🎒"));
        products.add(new Product("Pencil Case", "School", 79, 4, "✏️"));
        products.add(new Product("Sticky Notes", "School", 39, 3, "📝"));
        products.add(new Product("Calculator", "School", 199, 7, "🧮"));
        products.add(new Product("Bond Paper", "School", 99, 4, "📄"));

        // LIFESTYLE
        products.add(new Product("Water Bottle", "Lifestyle", 99, 5, "🧴"));
        products.add(new Product("Coffee Mug", "Lifestyle", 89, 4, "☕"));
        products.add(new Product("Desk Lamp", "Lifestyle", 199, 6, "💡"));
        products.add(new Product("Lunch Box", "Lifestyle", 129, 5, "🍱"));
        products.add(new Product("Mini Umbrella", "Lifestyle", 149, 6, "☂️"));
        products.add(new Product("Alarm Clock", "Lifestyle", 179, 5, "⏰"));

        // CLOTHING
        products.add(new Product("Basic T-Shirt", "Clothing", 149, 6, "👕"));
        products.add(new Product("Baseball Cap", "Clothing", 99, 4, "🧢"));
        products.add(new Product("Socks (3 Pairs)", "Clothing", 79, 3, "🧦"));
        products.add(new Product("Canvas Tote Bag", "Clothing", 129, 5, "👜"));
        products.add(new Product("Hoodie", "Clothing", 399, 8, "🧥"));

        // HOME
        products.add(new Product("Throw Pillow", "Home", 149, 5, "🛏️"));
        products.add(new Product("Storage Box", "Home", 119, 4, "📦"));
        products.add(new Product("Wall Clock", "Home", 199, 6, "🕒"));
        products.add(new Product("Table Organizer", "Home", 99, 4, "🗂️"));

        // BEAUTY
        products.add(new Product("Hair Brush", "Beauty", 59, 3, "🪮"));
        products.add(new Product("Compact Mirror", "Beauty", 49, 3, "🪞"));
        products.add(new Product("Makeup Pouch", "Beauty", 99, 4, "💄"));
        products.add(new Product("Comb Set", "Beauty", 39, 2, "💇"));

    Random random = new Random();

        for (Product p : products) {
            p.stock = random.nextInt(20) + 1;
        }

        // RANDOMIZE PRODUCT DISPLAY ORDER
        Collections.shuffle(products);


    }



        private void styleFrame() {
            frame.getContentPane().setBackground(BG);
            frame.setVisible(true);
        }

        private JLabel label(String text, int size, boolean bold, Color color) {
            JLabel l = new JLabel(text);
            l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
            l.setForeground(color);
            return l;
        }

        private JTextField textField(String hint, int columns) {
            JTextField f = new JTextField(columns);
            f.setFont(new Font("Segoe UI", Font.PLAIN, 15));


            f.setForeground(WHITE);
f.setCaretColor(WHITE);
f.setBackground(Color.WHITE);

f.setBorder(new CompoundBorder(
    new LineBorder(BORDER, 1, true),
    new EmptyBorder(10, 12, 10, 12)
));
            f.setToolTipText(hint);
            return f;
        }

        private JPasswordField passwordField() {
            JPasswordField f = new JPasswordField(20);
            f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            f.setForeground(WHITE);
f.setCaretColor(WHITE);
f.setBackground(Color.WHITE);

f.setBorder(new CompoundBorder(
    new LineBorder(BORDER, 1, true),
    new EmptyBorder(10, 12, 10, 12)
));
            return f;
        }

        
private JButton button(String text, boolean primary) {

    JButton b = new JButton(text);

    b.setFont(new Font("Segoe UI", Font.BOLD, 14));

    b.setForeground(primary ? Color.WHITE : NAVY);

    b.setBackground(primary ? ORANGE : PANEL2);

    b.setFocusPainted(false);

    b.setOpaque(true);

    b.setCursor(
        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
    );

    b.setBorder(new CompoundBorder(
        new LineBorder(
            primary ? ORANGE : BORDER,
            1,
            true
        ),
        new EmptyBorder(11, 18, 11, 18)
    ));

    return b;
}


        private JPanel panel(LayoutManager layout) {
            JPanel p = new JPanel(layout);
            p.setBackground(PANEL);
            return p;
        }

        private void showLogin() {
            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            JPanel card = panel(new GridBagLayout());
            card.setBorder(new CompoundBorder(new LineBorder(new Color(58, 60, 67), 1, true),
                    new EmptyBorder(35, 45, 35, 45)));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1; c.insets = new Insets(8, 0, 8, 0);

            JLabel logo = label("SMARTCART", 34, true, ORANGE);
            logo.setHorizontalAlignment(SwingConstants.CENTER);
            card.add(logo, c);
            c.gridy++;
            JLabel subtitle = label("SMART SHOPPING. SMARTER SPENDING.", 12, true, MUTED);
            subtitle.setHorizontalAlignment(SwingConstants.CENTER);
            card.add(subtitle, c);
            c.gridy++;
            card.add(label("Username", 13, true, WHITE), c);
            c.gridy++;
            JTextField username = textField("Enter username", 22);
            card.add(username, c);
            c.gridy++;
            card.add(label("Password", 13, true, WHITE), c);
            c.gridy++;
            JPasswordField password = passwordField();
            card.add(password, c);
            c.gridy++;
            JButton login = button("LOGIN", true);
            card.add(login, c);
            c.gridy++;
            JButton signup = button("CREATE AN ACCOUNT", false);
            card.add(signup, c);
            c.gridy++;
            JLabel note = label("New to SmartCart? Create your free account.", 12, false, MUTED);
            note.setHorizontalAlignment(SwingConstants.CENTER);
            card.add(note, c);

            login.addActionListener(e -> {
                String u = username.getText().trim();
                char[] pw = password.getPassword();
                if (u.isEmpty() || pw.length == 0) {
                    JOptionPane.showMessageDialog(frame, "Please enter your username and password.");
                    return;
                }
            if (u.equalsIgnoreCase("admin") && new String(pw).equals("Admin123")) {
        currentUser = "admin";
        showAdminDashboard();

    } else if (authenticate(u, pw)) {

        currentUser = u;

        String role = getAccountRole(u);

        if (role.equalsIgnoreCase("Seller")) {

            showSellerDashboard();

        } else {

            showDashboard();
        }
    } else {
        JOptionPane.showMessageDialog(frame,
                "Account not found or password is incorrect.\nPlease create an account if you are a new user.",
                "Login unsuccessful", JOptionPane.INFORMATION_MESSAGE);
    }
                Arrays.fill(pw, '\0');
            });
            signup.addActionListener(e -> showSignup());
            password.addActionListener(e -> login.doClick());

            root.add(card);
            frame.setContentPane(root);
            styleFrame();
        }

        private void showSignup() {
            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            JPanel card = panel(new GridBagLayout());
            card.setBorder(new CompoundBorder(new LineBorder(new Color(58, 60, 67), 1, true),
                    new EmptyBorder(30, 40, 30, 40)));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1; c.insets = new Insets(7, 0, 7, 0);
            JLabel title = label("CREATE ACCOUNT", 27, true, ORANGE);
            title.setHorizontalAlignment(SwingConstants.CENTER);
            card.add(title, c);
            c.gridy++; card.add(label("Choose a username", 13, true, WHITE), c);
            c.gridy++; JTextField user = textField("Username", 22); card.add(user, c);
            c.gridy++; card.add(label("Create password", 13, true, WHITE), c);
            c.gridy++; JPasswordField pass = passwordField(); card.add(pass, c);
            c.gridy++; card.add(label("Confirm password", 13, true, WHITE), c);
            c.gridy++; JPasswordField confirm = passwordField(); card.add(confirm, c);

            c.gridy++;

    card.add(label("Account Type", 13, true, WHITE), c);

    c.gridy++;

    JComboBox<String> accountType = new JComboBox<>(
        new String[]{"Customer", "Seller"}
    );

    card.add(accountType, c);
            c.gridy++; JButton create = button("CREATE ACCOUNT", true); card.add(create, c);
            c.gridy++; JButton back = button("BACK TO LOGIN", false); card.add(back, c);

            create.addActionListener(e -> {
                String u = user.getText().trim();
                char[] p1 = pass.getPassword(), p2 = confirm.getPassword();
                if (u.isEmpty() || p1.length == 0 || p2.length == 0) {
                    JOptionPane.showMessageDialog(frame, "Please complete all fields.");
                } else if (u.contains("|") || u.length() < 3) {
                    JOptionPane.showMessageDialog(frame, "Username must be at least 3 characters and cannot contain |.");
                } else if (!Arrays.equals(p1, p2)) {
                    JOptionPane.showMessageDialog(frame, "Passwords do not match.");
                } else if (p1.length < 6) {
                    JOptionPane.showMessageDialog(frame, "Use a password with at least 6 characters.");
                } else if (userExists(u)) {
                    JOptionPane.showMessageDialog(frame, "That username is already registered.");
                } else if (saveUser(
        u,
        p1,
        accountType.getSelectedItem().toString()
    )) {
                    JOptionPane.showMessageDialog(frame, "Account created! You can now log in.");
                    showLogin();
                }
                Arrays.fill(p1, '\0'); Arrays.fill(p2, '\0');
            });
            back.addActionListener(e -> showLogin());
            root.add(card);
            frame.setContentPane(root);
            frame.revalidate(); frame.repaint();
        }
    private boolean userExists(String username) {

        for (String line : readAccounts()) {

            String[] a = line.split("\\|", -1);

            if (a.length >= 3 &&
                a[0].equalsIgnoreCase(username)) {

                return true;
            }
        }

        return false;
    }

        private List<String> readAccounts() {
            try {
                if (Files.exists(ACCOUNT_FILE)) return Files.readAllLines(ACCOUNT_FILE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Could not read local account file: " + ex.getMessage());
            }
            return new ArrayList<>();
        }
    private boolean saveUser(
            String username,
            char[] password,
            String role) {

        try {

            byte[] salt = new byte[16];

            SecureRandom.getInstanceStrong().nextBytes(salt);

            String hash = hashPassword(password, salt);

            String line = username + "|"
                    + Base64.getEncoder().encodeToString(salt)
                    + "|"
                    + hash
                    + "|"
                    + role;

            Files.writeString(
                ACCOUNT_FILE,
                line + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );

            return true;

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                frame,
                "Could not save account: " + ex.getMessage()
            );

            return false;
        }
    }

        private String getAccountRole(String username) {
        for (String line : readAccounts()) {
            String[] a = line.split("\\|", -1);

            if (a.length >= 4 && a[0].equalsIgnoreCase(username)) {
                return a[3];
            }
        }

        return "CUSTOMER";
    }

        private String hashPassword(char[] password, byte[] salt) throws Exception {
            PBEKeySpec spec = new PBEKeySpec(password, salt, 120000, 256);
            try {
                byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
                return Base64.getEncoder().encodeToString(hash);
            } finally { spec.clearPassword(); }
        } 
private boolean authenticate(String username, char[] password) {

    for (String line : readAccounts()) {

        String[] account = line.split("\\|", -1);

        if (account.length >= 4 &&
                account[0].equalsIgnoreCase(username)) {

            try {
                byte[] salt = Base64.getDecoder().decode(account[1]);

                String enteredHash = hashPassword(password, salt);

                return enteredHash.equals(account[2]);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Login error: " + ex.getMessage()
                );

                return false;
            }
        }
    }

    return false;
}


        private void showDashboard() {
            JPanel root = new JPanel(new BorderLayout(0, 0));
            root.setBackground(BG);
            root.add(buildSidebar(), BorderLayout.WEST);

            

    JPanel main = new JPanel(
    new BorderLayout(0, 18)
);

main.setBackground(BG);
main.setOpaque(true);

            main.setBorder(new EmptyBorder(25, 28, 25, 28));
            JPanel top = new JPanel(new BorderLayout(15, 10));
            top.setOpaque(false);
            JPanel heading = new JPanel();
            heading.setOpaque(false); heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
            heading.add(label("Good day, " + currentUser + "!", 25, true, WHITE));
            heading.add(label("Find what you need and shop within your budget.", 13, false, MUTED));
            top.add(heading, BorderLayout.WEST);
            JButton settings = button("⚙ Settings", false);
            settings.addActionListener(e -> showSettings());
            top.add(settings, BorderLayout.EAST);
            main.add(top, BorderLayout.NORTH);

            content = new JPanel(new BorderLayout(0, 15));
            content.setOpaque(false);
            JPanel searchRow = new JPanel(new BorderLayout(10, 0));
            searchRow.setOpaque(false);
            searchField = textField("Search products...", 25);
            searchRow.add(searchField, BorderLayout.CENTER);
            JButton search = button("SEARCH", true);
            searchRow.add(search, BorderLayout.EAST);
    JPanel priceRange = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
    priceRange.setOpaque(false);

    priceRange.add(label("PRICE RANGE: ₱", 12, true, ORANGE));

    minPriceField = textField("Minimum", 7);
    maxPriceField = textField("Maximum", 7);

    priceRange.add(minPriceField);
    priceRange.add(label("TO", 12, true, MUTED));
    priceRange.add(maxPriceField);

    JButton filterButton = button("APPLY FILTER", true);
    filterButton.addActionListener(e -> refreshProducts());

    priceRange.add(filterButton);

    searchField.addActionListener(e -> refreshProducts());
    minPriceField.addActionListener(e -> refreshProducts());
    maxPriceField.addActionListener(e -> refreshProducts());

            JPanel categoryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            categoryRow.setOpaque(false);
            for (String cat : new String[]{
        "All",
        "Electronics",
        "School",
        "Lifestyle",
        "Clothing",
        "Home",
        "Beauty"
    }) {
                JButton cb = button(cat, cat.equals(selectedCategory));
                cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                cb.addActionListener(e -> { selectedCategory = cat; refreshProducts(); });
                categoryRow.add(cb);
            }
            JPanel searchAndCategories = new JPanel();
            searchAndCategories.setOpaque(false);
            searchAndCategories.setLayout(new BoxLayout(searchAndCategories, BoxLayout.Y_AXIS));
            
    searchAndCategories.add(searchRow);
    searchAndCategories.add(Box.createVerticalStrut(10));
    searchAndCategories.add(priceRange);
    searchAndCategories.add(Box.createVerticalStrut(10));
    searchAndCategories.add(categoryRow);

            content.add(searchAndCategories, BorderLayout.NORTH);

            JPanel cards = new JPanel(new GridLayout(0, 3, 14, 14));
            cards.setOpaque(false);
            JScrollPane scroll = new JScrollPane(cards);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(BG);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            content.add(scroll, BorderLayout.CENTER);
            search.addActionListener(e -> refreshProducts());
            searchField.addActionListener(e -> refreshProducts());

            JPanel budgetPanel = panel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            budgetPanel.setBorder(new EmptyBorder(4, 8, 4, 8));
            budgetPanel.add(label("MY BUDGET (₱)", 13, true, ORANGE));
            budgetField = textField("Enter amount", 10);
            budgetPanel.add(budgetField);
            JButton recommend = button("FIND SMART PICKS", true);
            recommend.addActionListener(e -> recommendWithKnapsack());
            budgetPanel.add(recommend);
            JButton cartButton = button("MY CART (" + cart.size() + ")", false);
            cartButton.addActionListener(e -> showCart());
            budgetPanel.add(cartButton);
            JButton ordersButton = button("MY ORDERS", false);

    ordersButton.addActionListener(e -> showMyOrders());

    budgetPanel.add(ordersButton);
            content.add(budgetPanel, BorderLayout.SOUTH);

            main.add(content, BorderLayout.CENTER);
            root.add(main, BorderLayout.CENTER);
            frame.setContentPane(root);
            refreshProducts();
            frame.revalidate(); frame.repaint();
        }

        private JPanel buildSidebar() {
            JPanel side = panel(new BorderLayout());

side.setBackground(NAVY);


            side.setPreferredSize(new Dimension(235, 0));
        side.setBorder(new EmptyBorder(28, 18, 22, 18));
            JLabel brand = label("SMARTCART", 25, true, ORANGE);

    brand.setBorder(
            new EmptyBorder(5, 8, 35, 0)
    );
            side.add(brand, BorderLayout.NORTH);
            JPanel nav = new JPanel();
            nav.setOpaque(false);
            nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
            String[] items = {"Dashboard", "All Products", "Smart Budget", "My Cart", "Settings"};
            for (String item : items) {
                JButton b = button(item, item.equals("Dashboard"));
                b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setPreferredSize(new Dimension(199, 50));

    b.setMaximumSize(new Dimension(199, 50));
                b.setAlignmentX(Component.LEFT_ALIGNMENT);
                b.addActionListener(e -> {
                    switch (item) {
                        case "My Cart": showCart(); break;
                        case "Settings": showSettings(); break;
                        case "Smart Budget":
                            String value = JOptionPane.showInputDialog(frame, "Enter your budget in pesos:");
                            if (value != null) { budgetField.setText(value); recommendWithKnapsack(); }
                            break;
                        default: selectedCategory = "All"; refreshProducts();
                    }
                });
                nav.add(b);

    nav.add(
            Box.createVerticalStrut(12)
    );
            }
            side.add(nav, BorderLayout.CENTER);
            JLabel foot = label(
    "SHOP SMART. SAVE MORE.",
    10,
    true,
    new Color(240, 232, 218)
);

            side.add(foot, BorderLayout.SOUTH);
            return side;
        }

    
    private void refreshProducts() {

        if (content == null) return;

        JScrollPane scroll = (JScrollPane) content.getComponent(1);
        JPanel cards = (JPanel) scroll.getViewport().getView();

        cards.removeAll();

        String q = searchField.getText().trim().toLowerCase();

        double minPrice = 0;
        double maxPrice = Double.MAX_VALUE;

        try {
            if (!minPriceField.getText().trim().isEmpty()) {
                minPrice = Double.parseDouble(
                    minPriceField.getText().trim().replace(",", "")
                );
            }

            if (!maxPriceField.getText().trim().isEmpty()) {
                maxPrice = Double.parseDouble(
                    maxPriceField.getText().trim().replace(",", "")
                );
            }

            if (minPrice < 0 || maxPrice < 0 || minPrice > maxPrice) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,
                "Please enter a valid price range.");
            cards.revalidate();
            cards.repaint();
            return;
        }

        
int count = 0;

// Track how many products are displayed per category
Map<String, Integer> categoryShown = new HashMap<>();

for (Product p : products) {

    boolean categoryMatch =
        selectedCategory.equals("All") ||
        p.category.equals(selectedCategory);

    boolean searchMatch =
        p.name.toLowerCase().contains(q) ||
        p.category.toLowerCase().contains(q);

    boolean priceMatch =
        p.price >= minPrice &&
        p.price <= maxPrice;

    if (p.status.equalsIgnoreCase("APPROVED")
            && categoryMatch
            && searchMatch
            && priceMatch) {

        int shown = categoryShown.getOrDefault(
            p.category, 0
        );

        // Maximum of 3 products per category
        if (shown >= 3) {
            continue;
        }

        cards.add(productCard(p));

        categoryShown.put(p.category, shown + 1);

        count++;
    }
}


        if (count == 0) {
            cards.add(label(
                "No products found. Try another keyword or budget.",
                15, false, MUTED
            ));
        }

        cards.revalidate();
        cards.repaint();
    }



    private void saveProducts() {
    try (ObjectOutputStream output =
            new ObjectOutputStream(
                Files.newOutputStream(PRODUCT_FILE))) {

        output.writeObject(products);

    } catch (IOException ex) {
        JOptionPane.showMessageDialog(frame,
            "Could not save products: " + ex.getMessage());
    }
}




private JLabel loadProductImage(Product p, int width, int height) {

    JLabel imageLabel = new JLabel();

    imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
    imageLabel.setVerticalAlignment(SwingConstants.CENTER);

    String fileName = p.name.toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "_")
        .replaceAll("^_|_$", "");

    // Check both possible folder locations
    Path[] folders = {
        Paths.get("images"),
        Paths.get("SmartCart", "images")
    };

    String[] extensions = {".jpg", ".jpeg", ".png"};

    System.out.println("Current folder: "
        + Paths.get("").toAbsolutePath());

    boolean loaded = false;

    for (Path folder : folders) {

        for (String extension : extensions) {

            Path imagePath = folder.resolve(
                fileName + extension
            );

            if (Files.exists(imagePath)) {

                try {

                    BufferedImage originalImage =
                        ImageIO.read(imagePath.toFile());

                    if (originalImage != null) {

                        Image scaledImage =
                            originalImage.getScaledInstance(
                                width,
                                height,
                                Image.SCALE_SMOOTH
                            );

                        imageLabel.setIcon(
                            new ImageIcon(scaledImage)
                        );

                        System.out.println(
                            "IMAGE LOADED: " + imagePath.toAbsolutePath()
                        );

                        loaded = true;
                        break;
                    }

                } catch (IOException ex) {

                    System.out.println(
                        "IMAGE ERROR: " + imagePath
                    );
                    ex.printStackTrace();
                }
            }
        }

        if (loaded) {
            break;
        }
    }

    if (!loaded) {

        System.out.println(
            "IMAGE NOT FOUND: " + fileName
        );

        imageLabel.setText(p.image);

        imageLabel.setFont(
            new Font("Segoe UI Emoji", Font.PLAIN, 55)
        );

        imageLabel.setForeground(NAVY);
    }

    return imageLabel;
}




    
    private JPanel productCard(Product p) {

        JPanel card = panel(new BorderLayout(8, 10));

        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(12, 12, 12, 12)


            
        ));

        // PRODUCT IMAGE AREA
        
   
// PRODUCT IMAGE AREA

JPanel imagePanel = new JPanel(new GridBagLayout());

imagePanel.setPreferredSize(
    new Dimension(250, 140)
);

imagePanel.setBackground(PANEL2);

// Load actual product picture
JLabel image = loadProductImage(p, 220, 125);

imagePanel.add(image);

card.add(imagePanel, BorderLayout.NORTH);



    JLabel badge = label(
            "POPULAR",
            11,
            true,
            ORANGE
    );

    badge.setBorder(
            new EmptyBorder(5, 5, 5, 5)
    );


        // PRODUCT DETAILS
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = label(p.name, 15, true, WHITE);
        JLabel category = label(p.category, 11, false, MUTED);
        JLabel price = label("₱" + money(p.price), 20, true, ORANGE);
    JLabel stockLabel = label(
            "Stocks: " + p.stock,
            13,
            true,
           p.stock > 0 ? GREEN : new Color(190, 55, 55)
    );
        info.add(name);
        info.add(Box.createVerticalStrut(5));
        info.add(category);
        info.add(Box.createVerticalStrut(8));
        info.add(price);
        
    info.add(Box.createVerticalStrut(8));
    info.add(stockLabel);

        card.add(info, BorderLayout.CENTER);

        // ADD TO CART
        
    JButton add = button(
            p.stock > 0 ? "＋ ADD TO CART" : "SOLD OUT",
            p.stock > 0
    );

    add.setEnabled(p.stock > 0);

    add.addActionListener(e -> {

        // CHECK STOCK FIRST
        if (p.stock <= 0) {
            JOptionPane.showMessageDialog(
                    frame,
                    p.name + " is sold out!",
                    "Out of Stock",
                    JOptionPane.WARNING_MESSAGE
            );

            refreshProducts();
            return;
        }

        
   cart.add(p);
cartRecommendationGroups.add("REGULAR ITEM");

        JOptionPane.showMessageDialog(
                frame,
                p.name + " added to your cart!\n"
                + "Remaining stocks: " + p.stock,
                "SmartCart",
                JOptionPane.INFORMATION_MESSAGE
        );

        // REFRESH PRODUCT CARDS
        refreshProducts();
    });




        JPanel productActions = new JPanel(
    new GridLayout(1, 2, 8, 0)
);

productActions.setOpaque(false);

JButton chatButton = button("CHAT SELLER", false);

chatButton.addActionListener(e -> {
    if (p.seller == null || p.seller.equalsIgnoreCase("admin")) {
        JOptionPane.showMessageDialog(frame,
            "This product does not have a seller chat.");
        return;
    }

    openChat(p.seller);
});

productActions.add(add);
productActions.add(chatButton);

card.add(productActions, BorderLayout.SOUTH);

        return card;
    }


        private String money(double n) { return String.format(Locale.US, "%,.2f", n); }

        // 0/1 Knapsack: each product can be selected once.
        // Budget is converted to centavos to avoid floating-point price errors.



        
private void recommendWithKnapsack() {

    try {
        String raw = budgetField.getText()
                .trim().replace(",", "");

        double budget = Double.parseDouble(raw);

        if (budget <= 0 || budget > 10000) {
            JOptionPane.showMessageDialog(frame,
                "Please enter a budget between ₱1 and ₱10,000.");
            return;
        }

        int capacity = (int) Math.round(budget * 100);

        // Get available and approved products
        List<Product> available = new ArrayList<>();

        for (Product p : products) {
            if (p.stock > 0 &&
                "APPROVED".equalsIgnoreCase(p.status) &&
                p.price > 0 && p.value > 0) {

                available.add(p);
            }
        }

        if (available.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                "No available products for recommendation.");
            return;
        }

        int n = available.size();

        // Dynamic programming initialization
        int[] dp = new int[capacity + 1];

        boolean[][] take =
            new boolean[n][capacity + 1];

        // Store DP table values at 11 budget capacities
        int[] checkpoints = new int[11];

        for (int j = 0; j <= 10; j++) {
            checkpoints[j] =
                (int) Math.round(capacity * j / 10.0);
        }

        List<Object[]> dpRows = new ArrayList<>();
        List<Object[]> transitionRows = new ArrayList<>();

        // Initial DP state
        Object[] initial = new Object[12];
        initial[0] = "INITIAL (No products)";

        for (int j = 0; j <= 10; j++) {
            initial[j + 1] = 0;
        }

        dpRows.add(initial);

        // PROCESS EACH PRODUCT
        for (int i = 0; i < n; i++) {

            Product p = available.get(i);

            int weight =
                (int) Math.round(p.price * 100);

            int score = p.value;

            if (weight <= 0) {
                continue;
            }

            // Previous DP state
            int[] previous = dp.clone();

            // Calculate exclusion and inclusion
            int exclude = previous[capacity];

            int include = -1;

            if (weight <= capacity) {
                include =
                    score + previous[capacity - weight];
            }

            int result =
                Math.max(exclude, include);

            String decision =
                include > exclude ? "INCLUDE" : "EXCLUDE";

            transitionRows.add(new Object[] {
                p.name,
                "₱" + money(p.price),
                score,
                exclude,
                include < 0 ? "Does not fit" : include,
                result,
                decision
            });

            // 0/1 KNAPSACK DP COMPUTATION
            for (int w = capacity; w >= weight; w--) {

                int candidate =
                    dp[w - weight] + score;

                if (candidate > dp[w]) {

                    dp[w] = candidate;
                    take[i][w] = true;
                }
            }

            // Save actual DP values after processing this item
            Object[] row = new Object[12];

            row[0] = p.name;

            for (int j = 0; j <= 10; j++) {
                row[j + 1] = dp[checkpoints[j]];
            }

            dpRows.add(row);
        }

        // RECONSTRUCT SELECTED PRODUCTS
        List<Product> chosen = new ArrayList<>();

        int w = capacity;

        for (int i = n - 1; i >= 0; i--) {

            Product p = available.get(i);

            int weight =
                (int) Math.round(p.price * 100);

            if (weight <= w && take[i][w]) {

                chosen.add(p);
                w -= weight;
            }
        }

        Collections.reverse(chosen);

        if (chosen.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                "No product combination fits your budget.");
            return;
        }

        double total = 0;
        int totalScore = 0;

        for (Product p : chosen) {
            total += p.price;
            totalScore += p.value;
        }

        // OPEN SEPARATE ANALYSIS WINDOW
        showKnapsackAnalysis(
            budget,
            chosen,
            available,
            dpRows,
            transitionRows,
            total,
            totalScore,
            dp[capacity]
        );

    } catch (NumberFormatException ex) {

        JOptionPane.showMessageDialog(frame,
            "Please enter a valid budget amount.");
    }
}



private void showKnapsackAnalysis(
        double budget,
        List<Product> chosen,
        List<Product> available,
        List<Object[]> dpRows,
        List<Object[]> transitionRows,
        double total,
        int totalScore,
        int maximumScore) {

    JDialog dialog = new JDialog(
        frame,
        "SmartCart | Knapsack Algorithm Analysis",
        true
    );

    dialog.setSize(1050, 720);
    dialog.setMinimumSize(new Dimension(850, 600));
    dialog.setLocationRelativeTo(frame);

    JPanel root = new JPanel(new BorderLayout(12, 12));
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(18, 20, 18, 20));

    // HEADER
    JPanel header = new JPanel();
    header.setOpaque(false);
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

    header.add(label(
        "SMARTCART ALGORITHM ANALYSIS",
        25, true, ORANGE
    ));

    header.add(label(
        "Understanding how your budget recommendations are calculated.",
        13, false, MUTED
    ));

    root.add(header, BorderLayout.NORTH);

    // FOUR ANALYSIS TABS
    JTabbedPane tabs = new JTabbedPane();

    tabs.addTab("1. Scoring & Formula",
        createScoringTab(available, budget));

    tabs.addTab("2. Dynamic Programming",
        createDynamicProgrammingTab(dpRows));

    tabs.addTab("3. State Transitions",
        createTransitionTab(transitionRows, budget));

    tabs.addTab("4. Recommended Items",
        createRecommendationTab(
            chosen, budget, total, totalScore, maximumScore
        ));

    root.add(tabs, BorderLayout.CENTER);

    // BOTTOM BUTTONS
    JPanel bottom = new JPanel(
        new FlowLayout(FlowLayout.RIGHT)
    );

    bottom.setOpaque(false);

    JButton addToCart =
        button("ADD RECOMMENDED ITEMS TO CART", true);

    JButton close =
        button("CLOSE", false);

    addToCart.addActionListener(e -> {

        int answer = JOptionPane.showConfirmDialog(
            dialog,
            "Add all recommended products to your cart?",
            "Confirm Recommendation",
            JOptionPane.YES_NO_OPTION
        );

        
if (answer == JOptionPane.YES_OPTION) {

    // Create a unique recommendation number
    String recommendationGroup =
        "RECOMMENDATION #" + nextRecommendationNumber++;

    for (Product p : chosen) {

        if (p.stock > 0) {

            cart.add(p);

            // Attach the recommendation label
            cartRecommendationGroups.add(
                recommendationGroup
            );
        }
    }

    JOptionPane.showMessageDialog(
        dialog,
        recommendationGroup +
        " successfully added to your cart!"
    );

    dialog.dispose();
    showDashboard();
}

    });

    close.addActionListener(e -> dialog.dispose());

    bottom.add(addToCart);
    bottom.add(close);

    root.add(bottom, BorderLayout.SOUTH);

    dialog.setContentPane(root);
    dialog.setVisible(true);
}


// TAB 1: PRODUCT SCORING
private JPanel createScoringTab(
        List<Product> available,
        double budget) {

    JPanel root = new JPanel(new BorderLayout(10, 10));
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(15, 15, 15, 15));

    String explanation =
        "PRODUCT SCORING AND FORMULA\n\n" +
        "SmartCart uses the assigned product value as its score.\n\n" +
        "Score(i) = Product.value\n\n" +
        "Total Score = Sum of selected product scores\n\n" +
        "Value-to-Price Ratio = Score(i) / Price(i)\n\n" +
        "Budget Constraint: Total Price <= ₱" +
        money(budget) + "\n\n" +
        "Note: Product scores are the sample values already " +
        "assigned in your Product objects. The ratio is " +
        "informational; the algorithm maximizes total score.";

    JTextArea info = createAnalysisArea(explanation);
    root.add(new JScrollPane(info), BorderLayout.NORTH);

    String[] columns = {
        "Product",
        "Price",
        "Value Score",
        "Value / Price Ratio"
    };

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            columns, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

    for (Product p : available) {

        double ratio = p.value / p.price;

        model.addRow(new Object[] {
            p.name,
            "₱" + money(p.price),
            p.value,
            String.format(Locale.US, "%.4f", ratio)
        });
    }

    JTable table = createAnalysisTable(model);

    root.add(new JScrollPane(table), BorderLayout.CENTER);

    return root;
}


// TAB 2: DYNAMIC PROGRAMMING
private JPanel createDynamicProgrammingTab(
        List<Object[]> dpRows) {

    JPanel root = new JPanel(new BorderLayout(10, 10));
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(15, 15, 15, 15));

    JTextArea explanation = createAnalysisArea(
        "DYNAMIC PROGRAMMING TABLE\n\n" +
        "DP[i][w] represents the maximum total product " +
        "score after considering the first i products " +
        "with a capacity of w.\n\n" +
        "DP[i][w] = max(\n" +
        "    DP[i-1][w],\n" +
        "    Score(i) + DP[i-1][w - Price(i)]\n" +
        ")\n\n" +
        "Each row shows the actual DP values after " +
        "processing a product. Capacity columns are " +
        "sampled across the full budget to keep the " +
        "table readable."
    );

    root.add(new JScrollPane(explanation), BorderLayout.NORTH);

    String[] columns = new String[12];

    columns[0] = "Product / State";

    for (int i = 0; i <= 10; i++) {
        columns[i + 1] = "Capacity " + (i * 10) + "%";
    }

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            dpRows.toArray(new Object[0][]),
            columns
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

    JTable table = createAnalysisTable(model);

    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    root.add(new JScrollPane(table), BorderLayout.CENTER);

    return root;
}


// TAB 3: STATE TRANSITIONS
private JPanel createTransitionTab(
        List<Object[]> transitionRows,
        double budget) {

    JPanel root = new JPanel(new BorderLayout(10, 10));
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(15, 15, 15, 15));

    JTextArea explanation = createAnalysisArea(
        "KNAPSACK STATE TRANSITIONS\n\n" +
        "The following calculations use the full budget " +
        "capacity of ₱" + money(budget) + ".\n\n" +
        "EXCLUDE = Previous maximum score without " +
        "the current product.\n\n" +
        "INCLUDE = Current product score + previous " +
        "maximum score at the remaining capacity.\n\n" +
        "RESULT = Maximum of INCLUDE and EXCLUDE.\n\n" +
        "The algorithm selects INCLUDE only when it " +
        "produces a strictly higher score. Ties use EXCLUDE."
    );

    root.add(new JScrollPane(explanation), BorderLayout.NORTH);

    String[] columns = {
        "Product",
        "Price",
        "Score",
        "Exclude",
        "Include",
        "Result",
        "Decision"
    };

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            transitionRows.toArray(new Object[0][]),
            columns
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

    JTable table = createAnalysisTable(model);

    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    root.add(new JScrollPane(table), BorderLayout.CENTER);

    return root;
}


// TAB 4: FINAL RECOMMENDATION
private JPanel createRecommendationTab(
        List<Product> chosen,
        double budget,
        double total,
        int totalScore,
        int maximumScore) {

    JPanel root = new JPanel(new BorderLayout(12, 12));
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(18, 18, 18, 18));

    String summary =
        "FINAL KNAPSACK RESULT\n\n" +
        "Your Budget: ₱" + money(budget) + "\n" +
        "Recommended Total: ₱" + money(total) + "\n" +
        "Remaining Budget: ₱" + money(budget - total) + "\n" +
        "Total Product Score: " + totalScore + "\n" +
        "Maximum DP Score: " + maximumScore + "\n" +
        "Number of Recommended Products: " + chosen.size();

    JTextArea info = createAnalysisArea(summary);

    root.add(new JScrollPane(info), BorderLayout.NORTH);

    String[] columns = {
        "Product",
        "Category",
        "Price",
        "Value Score"
    };

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            columns, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

    for (Product p : chosen) {

        model.addRow(new Object[] {
            p.name,
            p.category,
            "₱" + money(p.price),
            p.value
        });
    }

    JTable table = createAnalysisTable(model);

    root.add(new JScrollPane(table), BorderLayout.CENTER);

    return root;
}


// REUSABLE ANALYSIS TEXT AREA
private JTextArea createAnalysisArea(String text) {

    JTextArea area = new JTextArea(text);

    area.setEditable(false);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    area.setForeground(WHITE);
    area.setBackground(PANEL);
    area.setBorder(new EmptyBorder(14, 14, 14, 14));

    return area;
}


// REUSABLE TABLE DESIGN
private JTable createAnalysisTable(
        javax.swing.table.DefaultTableModel model) {

    JTable table = new JTable(model);

    table.setRowHeight(32);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.setForeground(WHITE);
    table.setBackground(PANEL);
    table.setGridColor(new Color(65, 67, 74));
    table.setSelectionBackground(ORANGE);
    table.setSelectionForeground(Color.BLACK);

    table.getTableHeader().setBackground(PANEL2);
    table.getTableHeader().setForeground(ORANGE);
    table.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );

    return table;
}



private List<Integer> selectRecommendationsForCheckout() {

    // Group cart indexes by recommendation name
    Map<String, List<Integer>> groups = new LinkedHashMap<>();

    for (int i = 0; i < cart.size(); i++) {

        String group = cartRecommendationGroups.get(i);

        groups.computeIfAbsent(
            group,
            k -> new ArrayList<>()
        ).add(i);
    }

    JPanel selectionPanel = new JPanel();
    selectionPanel.setLayout(
        new BoxLayout(selectionPanel, BoxLayout.Y_AXIS)
    );

    Map<String, JCheckBox> checkboxes = new LinkedHashMap<>();

    selectionPanel.add(new JLabel(
        "Select which recommendations you want to purchase:"
    ));

    selectionPanel.add(Box.createVerticalStrut(12));

    for (Map.Entry<String, List<Integer>> entry
            : groups.entrySet()) {

        String groupName = entry.getKey();
        List<Integer> indexes = entry.getValue();

        double groupTotal = 0;

        for (int index : indexes) {
            groupTotal += cart.get(index).price;
        }

        JCheckBox checkBox = new JCheckBox(
            groupName
            + " (" + indexes.size() + " products)"
            + " - ₱" + money(groupTotal)
        );

        checkboxes.put(groupName, checkBox);
        selectionPanel.add(checkBox);
    }

    int result = JOptionPane.showConfirmDialog(
        frame,
        new JScrollPane(selectionPanel),
        "SELECT RECOMMENDATIONS",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
        return new ArrayList<>();
    }

    // Collect selected cart indexes
    List<Integer> selectedIndexes = new ArrayList<>();

    for (Map.Entry<String, JCheckBox> entry
            : checkboxes.entrySet()) {

        if (entry.getValue().isSelected()) {

            selectedIndexes.addAll(
                groups.get(entry.getKey())
            );
        }
    }

    if (selectedIndexes.isEmpty()) {

        JOptionPane.showMessageDialog(
            frame,
            "Please select at least one recommendation."
        );

        return new ArrayList<>();
    }

    Collections.sort(selectedIndexes);

    return selectedIndexes;
}







        
    private void showCart() {

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        header.add(
            label("MY SHOPPING CART", 27, true, ORANGE),
            BorderLayout.WEST
        );

        header.add(
            label("Your selected products", 13, false, MUTED),
            BorderLayout.SOUTH
        );

        root.add(header, BorderLayout.NORTH);

        // CART ITEMS
        JPanel itemsPanel = new JPanel();
        itemsPanel.setBackground(BG);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));

        double total = 0;

        if (cart.isEmpty()) {

            JLabel empty = label(
                "🛒 Your cart is empty!",
                22, true, MUTED
            );

            empty.setAlignmentX(Component.CENTER_ALIGNMENT);

            itemsPanel.add(Box.createVerticalStrut(100));
            itemsPanel.add(empty);

        } else {

            String previousGroup = "";

            for (int i = 0; i < cart.size(); i++) {

                Product p = cart.get(i);
                total += p.price;

                final int index = i;



String currentGroup =
    cartRecommendationGroups.get(i);

// Only create a heading when the group changes
if (!currentGroup.equals(previousGroup)) {

    // Add a larger gap between recommendation groups
    itemsPanel.add(Box.createVerticalStrut(18));

    JPanel groupHeader = new JPanel(new BorderLayout());

    groupHeader.setBackground(new Color(43, 45, 53));

    groupHeader.setBorder(new CompoundBorder(
        new LineBorder(ORANGE, 2, true),
        new EmptyBorder(12, 15, 12, 15)
    ));

    JLabel groupTitle = label(
        currentGroup,
        17,
        true,
        ORANGE
    );

    groupHeader.add(groupTitle, BorderLayout.WEST);

    groupHeader.setMaximumSize(new Dimension(
        Integer.MAX_VALUE, 48
    ));

    groupHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

    itemsPanel.add(groupHeader);

    itemsPanel.add(Box.createVerticalStrut(10));

    previousGroup = currentGroup;
}





                JPanel item = panel(new BorderLayout(15, 5));

                item.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(12, 12, 12, 12)
                ));

                item.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE, 105
                ));

                // PRODUCT IMAGE
                JPanel picture = new JPanel(new GridBagLayout());
                picture.setPreferredSize(new Dimension(85, 75));
                picture.setBackground(PANEL2);

                picture.add(loadProductImage(p, 70, 65));

                item.add(picture, BorderLayout.WEST);

                // PRODUCT INFORMATION
                JPanel details = new JPanel();
                details.setOpaque(false);
                details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

                details.add(label(p.name, 15, true, WHITE));
                details.add(Box.createVerticalStrut(5));
                details.add(label(p.category, 11, false, MUTED));


                details.add(Box.createVerticalStrut(5));

String recommendationGroup =
    cartRecommendationGroups.get(index);

details.add(label(
    "SOURCE: " + recommendationGroup,
    11,
    true,
    recommendationGroup.equals("REGULAR ITEM")
        ? MUTED : ORANGE
));

details.add(Box.createVerticalStrut(5));




                details.add(Box.createVerticalStrut(5));
                details.add(label(
                    "₱" + money(p.price),
                    17, true, ORANGE
                ));

                item.add(details, BorderLayout.CENTER);

                // REMOVE BUTTON
                
    JButton remove = button("REMOVE", false);

    
remove.addActionListener(e -> {

    // Remove product from cart
    cart.remove(index);

    // Remove its corresponding recommendation label
    cartRecommendationGroups.remove(index);

    // Refresh cart display
    showCart();
});



                item.add(remove, BorderLayout.EAST);

                itemsPanel.add(item);
                itemsPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        root.add(scroll, BorderLayout.CENTER);

        // TOTAL AND BUTTONS
        JPanel bottom = panel(new BorderLayout(10, 10));
        bottom.setBorder(new EmptyBorder(12, 5, 5, 5));

        JLabel totalLabel = label(
            "TOTAL: ₱" + money(total),
            23, true, ORANGE
        );

        bottom.add(totalLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton clear = button("CLEAR CART", false);

        clear.addActionListener(e -> {
            if (cart.isEmpty()) return;

            int answer = JOptionPane.showConfirmDialog(
                frame,
                "Remove all products from your cart?",
                "Clear Cart",
                JOptionPane.YES_NO_OPTION
            );

        
    if (answer == JOptionPane.YES_OPTION) {

    cart.clear();
cartRecommendationGroups.clear();
    
        showCart();
    }

    });
        
    JButton checkout = button("CHECKOUT / PAY", true);

    checkout.addActionListener(e -> {
        checkoutCart();
    });
    JButton back = button("CONTINUE SHOPPING", true);

        back.addActionListener(e -> showDashboard());

    buttons.add(clear);
    buttons.add(checkout);
    buttons.add(back);

        bottom.add(buttons, BorderLayout.SOUTH);

        root.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();
        }

        private void showSettings() {
            JPanel root = new JPanel(new BorderLayout(20, 20));
            root.setBackground(BG); root.setBorder(new EmptyBorder(28, 35, 28, 35));
            root.add(label("SETTINGS", 28, true, ORANGE), BorderLayout.NORTH);
            JPanel list = panel(new GridLayout(0, 1, 8, 8));
            String[][] options = {
                {"My Profile", "View your current username"},
                {"Account Settings", "Account and sign-in information"},
                {"Shopping Preferences", "Product browsing preferences"},
                {"Budget Settings", "Set and manage your shopping budget"},
                {"Product Categories", "Electronics, School, Lifestyle and Clothing"},
                {"Notifications", "SmartCart shopping messages"},
                {"About SmartCart", "Application information and algorithm"}
            };
            for (String[] option : options) {
                JButton b = button(option[0] + "     ›     " + option[1], false);
                b.setHorizontalAlignment(SwingConstants.LEFT);
                b.addActionListener(e -> openSetting(option[0]));
                list.add(b);
            
            }
        
            root.add(list, BorderLayout.CENTER);
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottom.setOpaque(false);
            JButton logout = button("LOG OUT", false);
            logout.addActionListener(e -> {
                currentUser = null; cart.clear(); showLogin();
            });
            JButton back = button("BACK TO DASHBOARD", true);
            back.addActionListener(e -> showDashboard());
            bottom.add(logout); bottom.add(back);
            root.add(bottom, BorderLayout.SOUTH);
            frame.setContentPane(root); frame.revalidate(); frame.repaint();
        }

    private void showMyOrders() {

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = label("MY ORDERS", 28, true, ORANGE);
        root.add(title, BorderLayout.NORTH);

    String[] columns = {
        "Order ID", "Date", "Items",
        "Total", "Payment", "Contact Number", "Status"
    };

        javax.swing.table.DefaultTableModel model =
            new javax.swing.table.DefaultTableModel(columns, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        // Show only orders belonging to the logged-in user
        List<Order> myOrders = new ArrayList<>();

        for (Order order : orders) {

            if (order.username.equals(currentUser)) {

                myOrders.add(order);

                model.addRow(new Object[] {
                    order.orderId,
                    order.orderDate,
                    order.items.replace("\n", ", "),
                    "₱" + money(order.total),
                    order.paymentMethod,
                    order.status
                });
            }
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);

        JScrollPane scroll = new JScrollPane(table);

        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);

        JButton track = button("TRACK ORDER", true);

        track.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Please select an order first."
                );

                return;
            }

            Order selectedOrder = myOrders.get(
                table.convertRowIndexToModel(row)
            );

            showOrderTracking(selectedOrder);
        });

        JButton back = button("BACK TO SHOPPING", false);

        back.addActionListener(e -> showDashboard());

        bottom.add(track);
        bottom.add(back);

        root.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();
    }

        private void openSetting(String name) {
            switch (name) {
                case "My Profile":
                    JOptionPane.showMessageDialog(frame, "Username: " + currentUser + "\nAccount: Local SmartCart account",
                            "My Profile", JOptionPane.INFORMATION_MESSAGE); break;
                case "Account Settings":
                    JOptionPane.showMessageDialog(frame, "You are signed in as " + currentUser
                            + ". Passwords a.re stored as salted PBKDF2 hashes in a local file.",
                            "Account Settin.gs", JOptionPane.INFORMATION_MESSAGE); break;
                case "Shopping Preferences":

                
                    JOptionPane.showMessageDialog(frame, "Browse products by category or use the search bar. "
                            + "Add products to your cart when you find what you need.",
                            "Shopping Preferences", JOptionPane.INFORMATION_MESSAGE); break;
                case "Budget Settings":
                    String amount = JOptionPane.showInputDialog(frame, "Enter your shopping budget (₱):");
                    if (amount != null) { budgetField.setText(amount); showDashboard(); recommendWithKnapsack(); } break;
                case "Product Categories":
                    JOptionPane.showMessageDialog(frame, "Available categories:\n• Electronics\n• School\n• Lifestyle\n• Clothing",
                            "Product Categories", JOptionPane.INFORMATION_MESSAGE); break;
                case "Notifications":
                    JOptionPane.showMessageDialog(frame, "Notifications are currently shown inside the application.",
                            "Notifications", JOptionPane.INFORMATION_MESSAGE); break;
                case "About SmartCart":
                    JOptionPane.showMessageDialog(frame, "SmartCart is a Java Swing shopping demo.\n"
                            + "It uses the 0/1 Knapsack Algorithm to select a high-value product combination "
                            + "that stays within your entered budget.\n\nProduct value scores are sample values.",
                            "About SmartCart", JOptionPane.INFORMATION_MESSAGE); break;
            }
        }


        
   

private void checkoutCart() {
    showCheckoutPage();




}

private void showCheckoutPage() {

    if (cart.isEmpty()) {
        JOptionPane.showMessageDialog(
            frame,
            "Your cart is empty!"
        );
        return;
    }

    // Group products by recommendation
    Map<String, List<Integer>> groups =
        new LinkedHashMap<>();

    for (int i = 0; i < cart.size(); i++) {

        String group = cartRecommendationGroups.get(i);

        groups.computeIfAbsent(
            group,
            k -> new ArrayList<>()
        ).add(i);
    }

    JPanel root = new JPanel(new BorderLayout(15, 15));
    root.setBackground(BG);
    root.setBorder(new EmptyBorder(25, 30, 25, 30));

    // HEADER
    JPanel header = new JPanel();
    header.setOpaque(false);
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

    header.add(label(
        "CHECKOUT",
        28, true, ORANGE
    ));

    header.add(label(
        "Choose which recommendations you want to purchase.",
        13, false, MUTED
    ));

    root.add(header, BorderLayout.NORTH);

    // RECOMMENDATION LIST
    JPanel listPanel = new JPanel();
    listPanel.setBackground(BG);
    listPanel.setLayout(
        new BoxLayout(listPanel, BoxLayout.Y_AXIS)
    );

    Map<String, JCheckBox> selections =
        new LinkedHashMap<>();

    for (Map.Entry<String, List<Integer>> entry
            : groups.entrySet()) {

        String groupName = entry.getKey();
        List<Integer> indexes = entry.getValue();

        double groupTotal = 0;
        StringBuilder productNames = new StringBuilder();

        for (int index : indexes) {

            Product p = cart.get(index);

            groupTotal += p.price;

            productNames.append("• ")
                .append(p.name)
                .append(" - ₱")
                .append(money(p.price))
                .append("\n");
        }

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(PANEL);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JCheckBox select = new JCheckBox(
            groupName
            + " (" + indexes.size() + " products)"
        );

        select.setFont(new Font(
            "Segoe UI", Font.BOLD, 16
        ));

        select.setForeground(ORANGE);
        select.setBackground(PANEL);
        select.setFocusPainted(false);

        selections.put(groupName, select);

        JTextArea productsText = new JTextArea(
            productNames.toString()
        );

        productsText.setEditable(false);
        productsText.setFocusable(false);
        productsText.setFont(new Font(
            "Segoe UI", Font.PLAIN, 13
        ));

        productsText.setForeground(WHITE);
        productsText.setBackground(PANEL);

        JLabel priceLabel = label(
            "GROUP TOTAL: ₱" + money(groupTotal),
            16, true, ORANGE
        );

        JPanel cardContent = new JPanel(
            new BorderLayout(5, 10)
        );

        cardContent.setOpaque(false);
        cardContent.add(select, BorderLayout.NORTH);
        cardContent.add(productsText, BorderLayout.CENTER);
        cardContent.add(priceLabel, BorderLayout.SOUTH);

        card.add(cardContent, BorderLayout.CENTER);

        card.setMaximumSize(new Dimension(
            Integer.MAX_VALUE, 200
        ));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        listPanel.add(card);
        listPanel.add(Box.createVerticalStrut(12));
    }

    JScrollPane scroll = new JScrollPane(listPanel);
    scroll.setBorder(null);
    scroll.getViewport().setBackground(BG);
    scroll.getVerticalScrollBar().setUnitIncrement(16);

    root.add(scroll, BorderLayout.CENTER);

    // TOTAL
    JLabel totalLabel = label(
        "SELECTED TOTAL: ₱0.00",
        23, true, ORANGE
    );

    Runnable updateTotal = () -> {

        double selectedTotal = 0;

        for (Map.Entry<String, JCheckBox> entry
                : selections.entrySet()) {

            if (entry.getValue().isSelected()) {

                for (int index : groups.get(entry.getKey())) {
                    selectedTotal += cart.get(index).price;
                }
            }
        }

        totalLabel.setText(
            "SELECTED TOTAL: ₱" + money(selectedTotal)
        );
    };

    for (JCheckBox checkBox : selections.values()) {
        checkBox.addActionListener(e -> updateTotal.run());
    }

    // BOTTOM BUTTONS
    JPanel bottom = panel(new BorderLayout(10, 10));

    bottom.setBorder(new EmptyBorder(12, 5, 5, 5));
    bottom.add(totalLabel, BorderLayout.NORTH);

    JPanel buttons = new JPanel(
        new FlowLayout(FlowLayout.RIGHT)
    );

    buttons.setOpaque(false);

    JButton back = button("BACK TO CART", false);
    JButton continueButton =
        button("CONTINUE TO PAYMENT", true);

    back.addActionListener(e -> showCart());

    continueButton.addActionListener(e -> {

        List<Integer> selectedIndexes =
            new ArrayList<>();

        for (Map.Entry<String, JCheckBox> entry
                : selections.entrySet()) {

            if (entry.getValue().isSelected()) {

                selectedIndexes.addAll(
                    groups.get(entry.getKey())
                );
            }
        }

        if (selectedIndexes.isEmpty()) {

            JOptionPane.showMessageDialog(
                frame,
                "Please select at least one recommendation."
            );

            return;
        }

        Collections.sort(selectedIndexes);

        processSelectedCheckout(selectedIndexes);
    });

    buttons.add(back);
    buttons.add(continueButton);

    bottom.add(buttons, BorderLayout.SOUTH);

    root.add(bottom, BorderLayout.SOUTH);

    frame.setContentPane(root);
    frame.revalidate();
    frame.repaint();
}


private void processSelectedCheckout(
        List<Integer> selectedIndexes) {

    // GET SELECTED PRODUCTS
    List<Product> selectedProducts = new ArrayList<>();

    for (int index : selectedIndexes) {
        selectedProducts.add(cart.get(index));
    }

    // COUNT QUANTITIES
    Map<Product, Integer> quantities =
        new IdentityHashMap<>();

    for (Product p : selectedProducts) {
        quantities.put(
            p,
            quantities.getOrDefault(p, 0) + 1
        );
    }

    // CHECK STOCK
    for (Map.Entry<Product, Integer> entry
            : quantities.entrySet()) {

        Product p = entry.getKey();
        int quantity = entry.getValue();

        if (p.stock < quantity) {

            JOptionPane.showMessageDialog(
                frame,
                p.name + " has insufficient stock!\n"
                + "Available stock: " + p.stock
                + "\nQuantity in cart: " + quantity,
                "Stock Error",
                JOptionPane.WARNING_MESSAGE
            );

            showCheckoutPage();
            return;
        }
    }

    // CALCULATE TOTAL
    double total = 0;

    for (Map.Entry<Product, Integer> entry
            : quantities.entrySet()) {

        total += entry.getKey().price * entry.getValue();
    }

    // PAYMENT METHODS
    String[] paymentMethods = {
        "COD (Cash on Delivery)",
        "GCash",
        "PayMaya"
    };

    JComboBox<String> paymentChoice =
        new JComboBox<>(paymentMethods);

    JPanel paymentPanel =
        new JPanel(new BorderLayout(10, 10));

    paymentPanel.add(
        new JLabel("Choose Payment Method:"),
        BorderLayout.NORTH
    );

    paymentPanel.add(
        paymentChoice,
        BorderLayout.CENTER
    );

    int choice = JOptionPane.showConfirmDialog(
        frame,
        paymentPanel,
        "Payment Method",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    String paymentMethod =
        paymentChoice.getSelectedItem().toString();

    // CONTACT NUMBER
    String contactNumber;

    while (true) {

        contactNumber = JOptionPane.showInputDialog(
            frame,
            "Enter your contact number:\n"
            + "The seller or rider will use this number to contact you."
        );

        if (contactNumber == null) {
            return;
        }

        contactNumber = contactNumber.trim();

        String cleanedNumber =
            contactNumber.replaceAll("[\\s\\-+]", "");

        if (cleanedNumber.matches("\\d{10,13}")) {
            break;
        }

        JOptionPane.showMessageDialog(
            frame,
            "Please enter a valid contact number.",
            "Invalid Number",
            JOptionPane.WARNING_MESSAGE
        );
    }

    // CONFIRM PURCHASE
    String message =
        "Selected Products: " + selectedProducts.size()
        + "\nPayment Method: " + paymentMethod
        + "\nTotal Amount: ₱" + money(total);

    if (paymentMethod.startsWith("COD")) {
        message += "\n\nConfirm your order?";
    } else {
        message += "\n\nConfirm simulated payment?";
    }

    int confirm = JOptionPane.showConfirmDialog(
        frame,
        message,
        "Confirm Purchase",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    // CREATE ORDER SUMMARY
    StringBuilder itemSummary = new StringBuilder();

    for (Map.Entry<Product, Integer> entry
            : quantities.entrySet()) {

        itemSummary.append(entry.getKey().name)
            .append(" x ")
            .append(entry.getValue())
            .append("\n");
    }

    // SAVE ORDER
    Order newOrder = new Order(
        nextOrderNumber++,
        currentUser,
        itemSummary.toString(),
        total,
        paymentMethod,
        contactNumber
    );

    orders.add(newOrder);

    // DEDUCT STOCK
    for (Map.Entry<Product, Integer> entry
            : quantities.entrySet()) {

        entry.getKey().stock -= entry.getValue();
    }

    // REMOVE ONLY PURCHASED PRODUCTS
    Collections.sort(
        selectedIndexes,
        Collections.reverseOrder()
    );

    for (int index : selectedIndexes) {

        cart.remove(index);
        cartRecommendationGroups.remove(index);
    }

    // SAVE UPDATED STOCK
    saveProducts();

    // SUCCESS MESSAGE
    if (paymentMethod.startsWith("COD")) {

        JOptionPane.showMessageDialog(
            frame,
            "Order placed successfully!\n"
            + "Payment Method: COD\n"
            + "Please pay upon delivery.",
            "Order Successful",
            JOptionPane.INFORMATION_MESSAGE
        );

    } else {

        JOptionPane.showMessageDialog(
            frame,
            "Payment successful!\n"
            + "Payment Method: " + paymentMethod,
            "Payment Successful",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    refreshProducts();
    showMyOrders();
}






    private void showOrderTracking(Order order) {

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        root.add(
            label("TRACK YOUR ORDER", 28, true, ORANGE),
            BorderLayout.NORTH
        );

        JPanel details = new JPanel();
        details.setBackground(PANEL);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBorder(new EmptyBorder(20, 20, 20, 20));

        details.add(label(
            "Order Number: SC" + order.orderId,
            18, true, WHITE
        ));

        details.add(Box.createVerticalStrut(10));

        details.add(label(
            "Order Date: " + order.orderDate,
            14, false, MUTED
        ));

        details.add(Box.createVerticalStrut(10));

        details.add(label(
            "Payment: " + order.paymentMethod,
            14, false, WHITE
        ));

        details.add(Box.createVerticalStrut(10));

        details.add(label(
            "Total: ₱" + money(order.total),
            20, true, ORANGE
        ));

        details.add(Box.createVerticalStrut(15));

        details.add(label("ORDER ITEMS", 16, true, WHITE));

        details.add(new JLabel("<html><pre>"
                + order.items.replace("\n", "<br>")
                + "</pre></html>"));

        details.add(Box.createVerticalStrut(20));

        details.add(label(
            "CURRENT STATUS: " + order.status,
            18, true, ORANGE
        ));

        details.add(Box.createVerticalStrut(15));

        String[] stages = {
            "Order Placed",
            "Processing",
            "Shipped",
            "Out for Delivery",
            "Delivered"
        };

        int currentStage = 0;

        for (int i = 0; i < stages.length; i++) {

            if (stages[i].equals(order.status)) {
                currentStage = i;
                break;
            }
        }

        for (int i = 0; i < stages.length; i++) {

            String mark;

            if (i < currentStage) {
                mark = "✓ ";
            } else if (i == currentStage) {
                mark = "▶ ";
            } else {
                mark = "○ ";
            }

            details.add(label(
                mark + stages[i],
                15,
                i == currentStage,
                i <= currentStage ? ORANGE : MUTED
            ));

            details.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(details);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);

        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);

        JButton back = button("BACK TO MY ORDERS", true);

        back.addActionListener(e -> showMyOrders());

        bottom.add(back);

        root.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();
    }

    private void showAdminDashboard() {


        




        if (!isAdmin()) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Admin access only."
            );
            showLogin();
            return;
        }

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        root.add(
                label("ADMIN DASHBOARD", 28, true, ORANGE),
                BorderLayout.NORTH
        );

        JTabbedPane tabs = new JTabbedPane();

        // ORDERS TAB
        JPanel ordersPanel = new JPanel(new BorderLayout(10, 10));
        ordersPanel.setBackground(BG);

        String[] columns = {
            "Order ID", "Customer", "Contact Number",
            "Items", "Total", "Payment", "Status"
        };

        javax.swing.table.DefaultTableModel model =
                new javax.swing.table.DefaultTableModel(
                        columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Order> orderRows = new ArrayList<>();

        for (Order order : orders) {
            orderRows.add(order);

        model.addRow(new Object[] {
        order.orderId,
        order.orderDate,
        order.items.replace("\n", ", "),
        "₱" + money(order.total),
        order.paymentMethod,
        order.contactNumber,
        order.status
    });
        }

        JTable orderTable = new JTable(model);
        orderTable.setRowHeight(28);

        ordersPanel.add(
                new JScrollPane(orderTable),
                BorderLayout.CENTER
        );

        JPanel orderActions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        orderActions.setOpaque(false);

        String[] statuses = {
            "Order Placed",
            "Processing",
            "Shipped",
            "Out for Delivery",
            "Delivered",
            "Cancelled"
        };

        JComboBox<String> statusChoice =
                new JComboBox<>(statuses);

        JButton updateStatus =
                button("UPDATE STATUS", true);

        updateStatus.addActionListener(e -> {

            int row = orderTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Select an order first."
                );
                return;
            }

            Order selectedOrder = orderRows.get(
                    orderTable.convertRowIndexToModel(row));

            String newStatus =
                    statusChoice.getSelectedItem().toString();

            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Change order SC" + selectedOrder.orderId
                    + " to " + newStatus + "?",
                    "Confirm Status",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            selectedOrder.status = newStatus;

            JOptionPane.showMessageDialog(
                    frame,
                    "Order status updated."
            );

            showAdminDashboard();
        });

        orderActions.add(new JLabel("New status:"));
        orderActions.add(statusChoice);
        orderActions.add(updateStatus);

        ordersPanel.add(orderActions, BorderLayout.SOUTH);

        tabs.addTab("Customer Orders", ordersPanel);

        // PRODUCT MANAGEMENT TAB
        JPanel productsPanel = new JPanel(new BorderLayout(10, 10));
        productsPanel.setBackground(BG);

        String[] productColumns = {
    "Product ID", "Product", "Category", "Price", "Stock"
};

        javax.swing.table.DefaultTableModel productModel =
                new javax.swing.table.DefaultTableModel(
                        productColumns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Product p : products) {
    productModel.addRow(new Object[] {
        generateProductId(p.name),
        p.name,
        p.category,
        p.price,
        p.stock
    });
}

        JTable productTable = new JTable(productModel);
        productTable.setRowHeight(28);

        productsPanel.add(
                new JScrollPane(productTable),
                BorderLayout.CENTER
        );

        JPanel productActions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        productActions.setOpaque(false);

        JButton addProduct = button("ADD PRODUCT", true);
        JButton editProduct = button("UPDATE PRODUCT", false);
        JButton deleteProduct = button("DELETE PRODUCT", false);

        addProduct.addActionListener(e -> {
            adminAddProduct();
        });

        editProduct.addActionListener(e -> {
            int row = productTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                        frame, "Select a product first.");
                return;
            }

            Product selected = products.get(
                    productTable.convertRowIndexToModel(row));

            adminEditProduct(selected);
        });

        deleteProduct.addActionListener(e -> {
            int row = productTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                        frame, "Select a product first.");
                return;
            }

            Product selected = products.get(
                    productTable.convertRowIndexToModel(row));

            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Delete " + selected.name + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                products.remove(selected);
                cart.removeIf(p -> p == selected);
                saveProducts();

                saveProducts();

                showAdminDashboard();
            }


            // USER MANAGEMENT TAB
JPanel usersPanel = new JPanel(new BorderLayout());
usersPanel.setBackground(BG);

String[] userColumns = {
    "Username", "Account Type"
};

javax.swing.table.DefaultTableModel userModel =
    new javax.swing.table.DefaultTableModel(userColumns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

for (String line : readAccounts()) {
    String[] account = line.split("\\|", -1);

    if (account.length >= 4) {
        userModel.addRow(new Object[] {
            account[0], account[3]
        });
    }
}

JTable userTable = new JTable(userModel);
userTable.setRowHeight(28);

usersPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

tabs.addTab("Manage Users", usersPanel);


        });

        productActions.add(addProduct);
        productActions.add(editProduct);
        productActions.add(deleteProduct);

        productsPanel.add(productActions, BorderLayout.SOUTH);

        tabs.addTab("Manage Products", productsPanel);
        

// PENDING PRODUCT APPROVAL TAB
JPanel approvalPanel = new JPanel(new BorderLayout(10, 10));
approvalPanel.setBackground(BG);

String[] approvalColumns = {
    "Product", "Seller", "Category", "Price", "Stock", "Status"
};

javax.swing.table.DefaultTableModel approvalModel =
    new javax.swing.table.DefaultTableModel(approvalColumns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

List<Product> pendingProducts = new ArrayList<>();

for (Product p : products) {
    if (p.status.equalsIgnoreCase("PENDING")) {
        pendingProducts.add(p);

        approvalModel.addRow(new Object[]{
            p.name, p.seller, p.category,
            "₱" + money(p.price), p.stock, p.status
        });
    }
}

JTable approvalTable = new JTable(approvalModel);
approvalTable.setRowHeight(28);

approvalPanel.add(
    new JScrollPane(approvalTable),
    BorderLayout.CENTER
);

JPanel approvalActions = new JPanel(
    new FlowLayout(FlowLayout.RIGHT)
);
approvalActions.setOpaque(false);

JButton approveButton = button("APPROVE PRODUCT", true);
JButton rejectButton = button("REJECT PRODUCT", false);

approveButton.addActionListener(e -> {
    int row = approvalTable.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(frame,
            "Select a product first.");
        return;
    }

    Product selected = pendingProducts.get(
        approvalTable.convertRowIndexToModel(row)
    );

    selected.status = "APPROVED";

    saveProducts();

    JOptionPane.showMessageDialog(frame,
        selected.name + " has been approved.");

    showAdminDashboard();
});

rejectButton.addActionListener(e -> {
    int row = approvalTable.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(frame,
            "Select a product first.");
        return;
    }

    Product selected = pendingProducts.get(
        approvalTable.convertRowIndexToModel(row)
    );

    selected.status = "REJECTED";

    saveProducts();

    JOptionPane.showMessageDialog(frame,
        selected.name + " has been rejected.");

    showAdminDashboard();
});

approvalActions.add(approveButton);
approvalActions.add(rejectButton);

approvalPanel.add(approvalActions, BorderLayout.SOUTH);

tabs.addTab("Product Approvals", approvalPanel);





        root.add(tabs, BorderLayout.CENTER);

        JButton logout = button("LOG OUT", false);

        logout.addActionListener(e -> {
            currentUser = null;
cart.clear();
cartRecommendationGroups.clear();
nextRecommendationNumber = 1;
showLogin();
        });

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        bottom.setOpaque(false);
        bottom.add(logout);

        root.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();
    }


private void saveMessages() {
    try (ObjectOutputStream output =
            new ObjectOutputStream(
                Files.newOutputStream(MESSAGE_FILE))) {

        output.writeObject(messages);

    } catch (IOException ex) {
        JOptionPane.showMessageDialog(frame,
            "Could not save messages: " + ex.getMessage());
    }
}

private void loadMessages() {
    if (!Files.exists(MESSAGE_FILE)) return;

    try (ObjectInputStream input =
            new ObjectInputStream(
                Files.newInputStream(MESSAGE_FILE))) {

        List<Message> saved =
            (List<Message>) input.readObject();

        messages.clear();
        messages.addAll(saved);

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame,
            "Could not load messages: " + ex.getMessage());
    }
}





    
private void adminAddProduct() {

    // PREDEFINED PRODUCT CATALOG
    // Format: Name, Category, Price, Value, Image

    String[][] catalog = {
        {"Tablet Stand", "Electronics", "249", "7", "📱"},
        {"Laptop Sleeve", "Electronics", "299", "8", "💻"},
        {"USB Flash Drive", "Electronics", "199", "6", "💾"},
        {"Desk Mat", "Home", "179", "5", "🖥️"},
        {"Bedside Organizer", "Home", "129", "4", "🗄️"},
        {"Reusable Water Jug", "Lifestyle", "159", "6", "🧴"},
        {"Travel Pouch", "Lifestyle", "119", "4", "👜"},
        {"Scientific Calculator", "School", "349", "9", "🧮"},
        {"Index Cards", "School", "49", "3", "📝"},
        {"Art Supplies Set", "School", "199", "7", "🎨"},
        {"Sunglasses", "Beauty", "149", "5", "🕶️"},
        {"Skincare Organizer", "Beauty", "129", "5", "🧴"},
        {"Wallet", "Clothing", "179", "6", "👛"},
        {"Bucket Hat", "Clothing", "129", "5", "🧢"},
        {"Laundry Basket", "Home", "199", "6", "🧺"}
    };

    // PRODUCT NAME DROPDOWN
    JComboBox<String> nameCombo = new JComboBox<>();

    for (String[] item : catalog) {

        boolean alreadyExists = false;

        for (Product p : products) {
            if (p.name.equalsIgnoreCase(item[0])) {
                alreadyExists = true;
                break;
            }
        }

        if (!alreadyExists) {
            nameCombo.addItem(item[0]);
        }
    }

    if (nameCombo.getItemCount() == 0) {
        JOptionPane.showMessageDialog(
            frame,
            "All products in the predefined catalog "
            + "have already been added."
        );
        return;
    }

    // CATEGORY DROPDOWN
    String[] categories = {
        "Electronics",
        "School",
        "Lifestyle",
        "Home",
        "Beauty",
        "Clothing"
    };

    JComboBox<String> categoryCombo =
        new JComboBox<>(categories);

    // OTHER FIELDS
    JTextField productIdField = new JTextField();
    JTextField priceField = new JTextField();
    JTextField imageField = new JTextField();
    JTextField stockField = new JTextField();

    // Automatically generated fields
    productIdField.setEditable(false);
    imageField.setEditable(false);

    // INTERNAL PRODUCT VALUE FOR RECOMMENDATION
    final int[] selectedValue = {0};

    // FILL DETAILS WHEN PRODUCT IS SELECTED
    Runnable updateProductDetails = () -> {

        String selectedName =
            (String) nameCombo.getSelectedItem();

        if (selectedName == null) return;

        for (String[] item : catalog) {

            if (item[0].equals(selectedName)) {

                categoryCombo.setSelectedItem(item[1]);

                priceField.setText(item[2]);

                imageField.setText(item[4]);

                selectedValue[0] =
                    Integer.parseInt(item[3]);

                productIdField.setText(
                    generateProductId(item[0])
                );

                break;
            }
        }
    };

    nameCombo.addActionListener(e ->
        updateProductDetails.run()
    );

    // FORM LAYOUT
    JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));

    form.add(new JLabel("Product Name:"));
    form.add(nameCombo);

    form.add(new JLabel("Category:"));
    form.add(categoryCombo);

    form.add(new JLabel("Product ID:"));
    form.add(productIdField);

    form.add(new JLabel("Price:"));
    form.add(priceField);

    form.add(new JLabel("Image / Emoji:"));
    form.add(imageField);

    form.add(new JLabel("Stock (Maximum 20):"));
    form.add(stockField);

    // INITIAL PRODUCT DETAILS
    updateProductDetails.run();

    int result = JOptionPane.showConfirmDialog(
        frame,
        form,
        "Add New Product",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    try {

        String name =
            nameCombo.getSelectedItem().toString();

        String category =
            categoryCombo.getSelectedItem().toString();

        double price =
            Double.parseDouble(priceField.getText().trim());

        int stock =
            Integer.parseInt(stockField.getText().trim());

        String image = imageField.getText().trim();

        if (price <= 0 || stock < 0 || stock > 20) {

            JOptionPane.showMessageDialog(
                frame,
                "Price must be greater than zero "
                + "and stock must be between 0 and 20."
            );

            return;
        }

        // PREVENT DUPLICATE PRODUCTS
        for (Product p : products) {

            if (p.name.equalsIgnoreCase(name)) {

                JOptionPane.showMessageDialog(
                    frame,
                    "This product already exists."
                );

                return;
            }
        }

        // CREATE PRODUCT
        Product p = new Product(
            name,
            category,
            price,
            selectedValue[0],
            image
        );

        p.stock = stock;

        products.add(p);

        saveProducts();

        JOptionPane.showMessageDialog(
            frame,
            "Product added successfully!\n\n"
            + "Product ID: " + generateProductId(name)
            + "\nProduct Name: " + name
            + "\nCategory: " + category
            + "\nStock: " + stock
        );

        showAdminDashboard();

    } catch (NumberFormatException ex) {

        JOptionPane.showMessageDialog(
            frame,
            "Please enter a valid price and stock quantity."
        );
    }
}


    private void adminEditProduct(Product p) {

        JTextField nameField = new JTextField(p.name);
        JTextField categoryField = new JTextField(p.category);
        JTextField priceField = new JTextField(
                String.valueOf(p.price));
        JTextField valueField = new JTextField(
                String.valueOf(p.value));
        JTextField imageField = new JTextField(p.image);
        JTextField stockField = new JTextField(
                String.valueOf(p.stock));
                


        Object[] fields = {
            "Product Name:", nameField,
            "Category:", categoryField,
            "Price:", priceField,
            "Product Value:", valueField,
            "Image / Emoji:", imageField,
            "Stock:", stockField
        };

        int result = JOptionPane.showConfirmDialog(
                frame,
                fields,
                "Update Product",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(
                    priceField.getText().trim());
            int value = Integer.parseInt(
                    valueField.getText().trim());
            String image = imageField.getText().trim();
            int stock = Integer.parseInt(
                    stockField.getText().trim());
                    
                    

            if (name.isEmpty() || category.isEmpty()
                    || price <= 0 || value < 0
                    || stock < 0) {
                throw new NumberFormatException();
            }

            p.name = name;
            p.category = category;
            p.price = price;
            p.value = value;
            p.image = image;
            p.stock = stock;
            saveProducts();

            JOptionPane.showMessageDialog(
                    frame,
                    "Product updated successfully."
            );

            showAdminDashboard();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Enter valid price, value, and stock."
            );
        }
    }

    private void showSellerDashboard() {

        

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = label(
            "SELLER DASHBOARD",
            28, true, ORANGE
        );

        root.add(title, BorderLayout.NORTH);

        JPanel productsPanel = new JPanel();
        productsPanel.setLayout(
            new BoxLayout(productsPanel, BoxLayout.Y_AXIS)
        );
        productsPanel.setBackground(BG);

        for (Product p : products) {

            if (!p.seller.equalsIgnoreCase(currentUser)) {
                continue;
            }

            JPanel card = panel(new BorderLayout(10, 10));

            card.setBorder(new EmptyBorder(12, 12, 12, 12));

            card.add(
                label(p.image + "  " + p.name, 17, true, WHITE),
                BorderLayout.CENTER
            );

            JLabel details = label(
                "₱" + money(p.price)
                + " | Stock: " + p.stock
                + " | " + p.status,
                13, true, ORANGE
            );

            card.add(details, BorderLayout.SOUTH);

            JButton editButton = button("UPDATE PRICE / STOCK", false);

editButton.addActionListener(e -> sellerEditProduct(p));

card.add(editButton, BorderLayout.NORTH);

productsPanel.add(card);
productsPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(productsPanel);

        scroll.getViewport().setBackground(BG);

        root.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        actions.setOpaque(false);

        JButton addProduct = button("ADD PRODUCT", true);

        JButton inbox = button("CUSTOMER MESSAGES", false);


        JButton sellerOrdersButton =
    button("MANAGE ORDERS", false);

sellerOrdersButton.addActionListener(
    e -> showSellerOrders()
);


        JButton logout = button("LOG OUT", false);

        addProduct.addActionListener(e -> sellerAddProduct());
        inbox.addActionListener(e -> showSellerInbox());

       

        logout.addActionListener(e -> {
            currentUser = null;
            showLogin();
        });

        actions.add(addProduct);
        actions.add(inbox);
        actions.add(sellerOrdersButton);
        actions.add(logout);

        root.add(actions, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();


        
    }


private void sellerEditProduct(Product p) {

    if (!p.seller.equalsIgnoreCase(currentUser)) {
        JOptionPane.showMessageDialog(frame,
            "You can only edit your own products.");
        return;
    }

    JTextField price = new JTextField(
        String.valueOf(p.price));

    JTextField stock = new JTextField(
        String.valueOf(p.stock));

    Object[] fields = {
        "New Price:", price,
        "New Stock (0 to 20):", stock
    };

    int result = JOptionPane.showConfirmDialog(
        frame,
        fields,
        "Update My Product",
        JOptionPane.OK_CANCEL_OPTION
    );

    if (result != JOptionPane.OK_OPTION) return;

    try {
        double newPrice = Double.parseDouble(
            price.getText().trim());

        int newStock = Integer.parseInt(
            stock.getText().trim());

        if (newPrice <= 0 || newStock < 0 || newStock > 20) {
            throw new NumberFormatException();
        }

        p.price = newPrice;
        p.stock = newStock;

        saveProducts();

        JOptionPane.showMessageDialog(frame,
            "Your product has been updated.");

        showSellerDashboard();

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(frame,
            "Enter a valid price and stock from 0 to 20.");
    }
}




private void showSellerOrders() {

    List<Order> sellerOrders = new ArrayList<>();

    for (Order order : orders) {
        boolean hasSellerProduct = false;

        for (Product p : products) {
            if (p.seller.equalsIgnoreCase(currentUser)
                    && order.items.contains(p.name + " x ")) {
                hasSellerProduct = true;
                break;
            }
        }

        if (hasSellerProduct) {
            sellerOrders.add(order);
        }
    }

    if (sellerOrders.isEmpty()) {
        JOptionPane.showMessageDialog(frame,
            "No orders containing your products yet.");
        return;
    }

    String[] choices = new String[sellerOrders.size()];

    for (int i = 0; i < sellerOrders.size(); i++) {
        Order o = sellerOrders.get(i);

        choices[i] = "SC" + o.orderId
            + " | " + o.username
            + " | " + o.status;
    }

    String selected = (String) JOptionPane.showInputDialog(
        frame,
        "Select an order:",
        "Seller Orders",
        JOptionPane.PLAIN_MESSAGE,
        null,
        choices,
        choices[0]
    );

    if (selected == null) return;

    int index = Arrays.asList(choices).indexOf(selected);

    if (index < 0) return;

    Order order = sellerOrders.get(index);

    String[] statuses = {
        "Order Placed",
        "Processing",
        "Shipped",
        "Out for Delivery",
        "Delivered"
    };

    String newStatus = (String) JOptionPane.showInputDialog(
        frame,
        "Update order status:",
        "Order Management",
        JOptionPane.PLAIN_MESSAGE,
        null,
        statuses,
        order.status
    );

    if (newStatus == null) return;

    order.status = newStatus;

    JOptionPane.showMessageDialog(frame,
        "Order status updated.");
}




    private void sellerAddProduct() {

        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        JTextField stock = new JTextField();
        JTextField image = new JTextField();

        Object[] fields = {

            "Product Name:", name,
            "Category:", category,
            "Price:", price,
            "Stock (Maximum 20):", stock,
            "Image / Emoji:", image

        };

        int result = JOptionPane.showConfirmDialog(
            frame,
            fields,
            "Submit Product for Approval",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            String productName = name.getText().trim();
            String productCategory = category.getText().trim();

            double productPrice = Double.parseDouble(
                price.getText().trim()
            );

            int productStock = Integer.parseInt(
                stock.getText().trim()
            );

            String productImage = image.getText().trim();

            if (productName.isEmpty()
                    || productCategory.isEmpty()
                    || productPrice <= 0
                    || productStock < 1
                    || productStock > 20) {

                throw new NumberFormatException();
            }

            Product p = new Product(
                productName,
                productCategory,
                productPrice,
                5,
                productImage.isEmpty() ? "📦" : productImage
            );

            p.seller = currentUser;
            p.stock = productStock;
            p.status = "PENDING";

            products.add(p);
            saveProducts();

            

            JOptionPane.showMessageDialog(
                frame,
                "Product submitted!\n"
                + "Waiting for admin approval."
            );

            showSellerDashboard();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                frame,
                "Enter valid product information.\n"
                + "Stock must be between 1 and 20."
            );
        }
    }



private void openChat(String seller) {

    if (seller == null || seller.equalsIgnoreCase("admin")) {
        JOptionPane.showMessageDialog(frame,
            "This seller cannot be contacted.");
        return;
    }

    JDialog dialog = new JDialog(
        frame,
        "Chat with " + seller,
        false
    );

    dialog.setSize(500, 450);
    dialog.setDefaultCloseOperation(
    JDialog.DISPOSE_ON_CLOSE
);
    dialog.setLocationRelativeTo(frame);
    dialog.setLayout(new BorderLayout(10, 10));

    JTextArea conversation = new JTextArea();
    conversation.setEditable(false);
    conversation.setLineWrap(true);
    conversation.setWrapStyleWord(true);

    JScrollPane scroll = new JScrollPane(conversation);

    JTextField messageField = new JTextField();
    JButton sendButton = button("SEND", true);

    JPanel bottom = new JPanel(new BorderLayout(8, 8));
    bottom.add(messageField, BorderLayout.CENTER);
    bottom.add(sendButton, BorderLayout.EAST);

    Runnable refreshChat = () -> {
        loadMessages();

        StringBuilder text = new StringBuilder();

        for (Message m : messages) {
            boolean sameConversation =
                (m.sender.equalsIgnoreCase(currentUser)
                    && m.receiver.equalsIgnoreCase(seller))
                ||
                (m.sender.equalsIgnoreCase(seller)
                    && m.receiver.equalsIgnoreCase(currentUser));

            if (sameConversation) {
                text.append(m.date)
                    .append(" | ")
                    .append(m.sender)
                    .append(": ")
                    .append(m.message)
                    .append("\n\n");
            }
        }

        conversation.setText(text.toString());
        conversation.setCaretPosition(
            conversation.getDocument().getLength()
        );
    };

    Runnable sendMessage = () -> {
        String message = messageField.getText().trim();

        if (message.isEmpty()) return;

        messages.add(new Message(
            currentUser,
            seller,
            message
        ));

        saveMessages();
        messageField.setText("");
        refreshChat.run();
    };

    sendButton.addActionListener(e -> sendMessage.run());
    messageField.addActionListener(e -> sendMessage.run());

    dialog.add(scroll, BorderLayout.CENTER);
    dialog.add(bottom, BorderLayout.SOUTH);

    javax.swing.Timer chatTimer =
        new javax.swing.Timer(1500, e -> refreshChat.run());

    dialog.addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosed(java.awt.event.WindowEvent e) {
            chatTimer.stop();
        }
    });

    refreshChat.run();
    chatTimer.start();

    dialog.setVisible(true);
}





private void showSellerInbox() {

    loadMessages();

    List<Message> incoming = new ArrayList<>();

    for (Message m : messages) {
        if (m.receiver.equalsIgnoreCase(currentUser)) {
            incoming.add(m);
        }
    }

    if (incoming.isEmpty()) {
        JOptionPane.showMessageDialog(frame,
            "You have no customer messages.");
        return;
    }

    String[] choices = new String[incoming.size()];

    for (int i = 0; i < incoming.size(); i++) {
        Message m = incoming.get(i);

        choices[i] = m.sender + ": " + m.message;
    }

    String selected = (String) JOptionPane.showInputDialog(
        frame,
        "Choose a customer conversation:",
        "Customer Messages",
        JOptionPane.PLAIN_MESSAGE,
        null,
        choices,
        choices[0]
    );

    if (selected == null) return;

    int index = Arrays.asList(choices).indexOf(selected);

    if (index < 0) return;

    String customer = incoming.get(index).sender;

    openChat(customer);
}


private String generateProductId(String productName) {

    int hash = productName
        .trim()
        .toUpperCase(java.util.Locale.ROOT)
        .hashCode();

    return "PRD-" + String.format(
        "%08X",
        hash
    );
}








        public static void main(String[] args) {
            SwingUtilities.invokeLater(SmartCart::new);
        }
    }