import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.SimpleDateFormat;

class Product {
    int id;
    String name;
    double price;
    String condition;
    boolean sold = false;
    boolean available = true;
    String seller;
    String listingDate;

    public Product(int id, String name, double price, String condition, String seller) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.condition = condition;
        this.seller = seller;
        this.listingDate = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }

    @Override
    public String toString() {
        return id + ". " + name + " - ₹" + price + " (" + condition + ")" + (sold ? " [SOLD]" : available ? "" : " [UNAVAILABLE]") + " | Listed on: " + listingDate;
    }
}

class ProductStore {
    private ArrayList<Product> productList = new ArrayList<>();
    private ArrayList<String> history = new ArrayList<>();
    private int idCounter = 1;

    public void addProduct(String name, double price, String condition, String seller) {
        productList.add(new Product(idCounter++, name, price, condition, seller));
    }

    public ArrayList<Product> getProducts() {
        return productList;
    }

    public ArrayList<Product> getUserProducts(String username) {
        ArrayList<Product> userProducts = new ArrayList<>();
        for (Product p : productList) {
            if (p.seller.equals(username)) {
                userProducts.add(p);
            }
        }
        return userProducts;
    }

    public void addToHistory(String record) {
        history.add(record);
    }

    public ArrayList<String> getHistory() {
        return history;
    }
}

class User {
    String username;
    String password;
    boolean isAdmin;

    public User(String username, String password, boolean isAdmin) {
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
    }
}

class UserStore {
    private static ArrayList<User> users = new ArrayList<>();

    static {
        users.add(new User("admin", "admin123", true));
    }

    public static void register(String username, String password) {
        users.add(new User(username, password, false));
    }

    public static boolean login(String username, String password) {
        for (User u : users) {
            if (u.username.equals(username) && u.password.equals(password)) {
                SecondHandShopApp.currentUser = u;
                return true;
            }
        }
        return false;
    }

    public static boolean isAdmin(String username) {
        for (User u : users) {
            if (u.username.equals(username)) {
                return u.isAdmin;
            }
        }
        return false;
    }
}

public class SecondHandShopApp {
    public static User currentUser;

    public static void main(String[] args) {
        applyDarkTheme();
        SwingUtilities.invokeLater(() -> new LoginPage());
    }

    public static void applyDarkTheme() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class LoginPage extends JFrame {
    JTextField idField;
    JPasswordField passField;
    static ProductStore store = new ProductStore();

    public LoginPage() {
        setTitle("Login/Register");
        setSize(300, 180);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2));

        idField = new JTextField();
        passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        add(new JLabel("Login ID:")); add(idField);
        add(new JLabel("Password:")); add(passField);
        add(loginBtn); add(registerBtn);

        loginBtn.addActionListener(e -> {
            String id = idField.getText();
            String pass = new String(passField.getPassword());
            if (UserStore.login(id, pass)) {
                dispose();
                new MainMenu(store);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login!");
            }
        });

        registerBtn.addActionListener(e -> {
            String id = idField.getText();
            String pass = new String(passField.getPassword());
            if (!id.isEmpty() && !pass.isEmpty()) {
                UserStore.register(id, pass);
                JOptionPane.showMessageDialog(this, "Registered successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Fill all fields to register.");
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class MainMenu extends JFrame {
    public MainMenu(ProductStore store) {
        setTitle("Second-Hand Shop");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2));

        JButton sellBtn = new JButton("Sell Item");
        JButton buyBtn = new JButton("Buy/View Items");
        JButton myListings = new JButton("My Listings");
        JButton historyBtn = new JButton("Purchase History");
        JButton statsBtn = new JButton("Statistics");
        JButton adminBtn = new JButton("Admin Panel");

        add(sellBtn); add(buyBtn);
        add(myListings); add(historyBtn);
        add(statsBtn);
        if (SecondHandShopApp.currentUser.isAdmin) add(adminBtn);

        sellBtn.addActionListener(e -> new SellPage(store));
        buyBtn.addActionListener(e -> new BuyPage(store));
        myListings.addActionListener(e -> new MyListingsPage(store));
        historyBtn.addActionListener(e -> new HistoryPage(store));
        statsBtn.addActionListener(e -> new StatsPage(store));
        adminBtn.addActionListener(e -> new AdminPage(store));

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class SellPage extends JFrame {
    public SellPage(ProductStore store) {
        setTitle("Sell Item");
        setSize(300, 200);
        setLayout(new GridLayout(4, 2));

        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField conditionField = new JTextField();
        JButton addBtn = new JButton("Add Item");

        add(new JLabel("Name:")); add(nameField);
        add(new JLabel("Price:")); add(priceField);
        add(new JLabel("Condition:")); add(conditionField);
        add(addBtn);

        addBtn.addActionListener(e -> {
            try {
                store.addProduct(nameField.getText(), Double.parseDouble(priceField.getText()), conditionField.getText(), SecondHandShopApp.currentUser.username);
                JOptionPane.showMessageDialog(this, "Item added!");
                nameField.setText(""); priceField.setText(""); conditionField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding item.");
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class BuyPage extends JFrame {
    public BuyPage(ProductStore store) {
        setTitle("Buy/View Items");
        setSize(500, 400);
        setLayout(new BorderLayout());

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> itemList = new JList<>(listModel);
        JButton buyButton = new JButton("Buy Selected Item");
        JTextField searchBar = new JTextField();

        for (Product p : store.getProducts()) {
            listModel.addElement(p.toString());
        }

        searchBar.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void insertUpdate(DocumentEvent e) { filter(); }

            public void filter() {
                String search = searchBar.getText().toLowerCase();
                listModel.clear();
                for (Product p : store.getProducts()) {
                    if (p.toString().toLowerCase().contains(search)) {
                        listModel.addElement(p.toString());
                    }
                }
            }
        });

        add(searchBar, BorderLayout.NORTH);
        add(new JScrollPane(itemList), BorderLayout.CENTER);
        add(buyButton, BorderLayout.SOUTH);

        buyButton.addActionListener(e -> {
            int index = itemList.getSelectedIndex();
            if (index != -1) {
                Product selected = store.getProducts().get(index);
                if (!selected.sold && selected.available) {
                    new BuyerDetailsForm(selected, itemList, index, listModel, store);
                } else {
                    JOptionPane.showMessageDialog(this, "Item unavailable.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item to buy.");
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class BuyerDetailsForm extends JFrame {
    public BuyerDetailsForm(Product product, JList<String> itemList, int index, DefaultListModel<String> listModel, ProductStore store) {
        setTitle("Buyer Details");
        setSize(300, 200);
        setLayout(new GridLayout(4, 2));

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JButton submitBtn = new JButton("Submit");

        add(new JLabel("Name:")); add(nameField);
        add(new JLabel("Phone:")); add(phoneField);
        add(new JLabel("Email:")); add(emailField);
        add(submitBtn);

        submitBtn.addActionListener(e -> {
            if (!nameField.getText().isEmpty() && !phoneField.getText().isEmpty() && !emailField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Thank you, " + nameField.getText() + "! Seller will contact you soon.");
                product.sold = true;
                store.addToHistory("Bought: " + product.name + " by " + nameField.getText());
                listModel.set(index, product.toString());
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Please fill in all details.");
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class MyListingsPage extends JFrame {
    public MyListingsPage(ProductStore store) {
        setTitle("My Listings");
        setSize(400, 300);
        setLayout(new BorderLayout());

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);

        for (Product p : store.getUserProducts(SecondHandShopApp.currentUser.username)) {
            model.addElement(p.toString());
        }

        add(new JScrollPane(list), BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class HistoryPage extends JFrame {
    public HistoryPage(ProductStore store) {
        setTitle("Purchase History");
        setSize(300, 200);

        DefaultListModel<String> model = new DefaultListModel<>();
        for (String h : store.getHistory()) {
            model.addElement(h);
        }

        add(new JScrollPane(new JList<>(model)));
        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class StatsPage extends JFrame {
    public StatsPage(ProductStore store) {
        setTitle("Marketplace Stats");
        setSize(300, 200);

        int total = store.getProducts().size();
        int sold = (int) store.getProducts().stream().filter(p -> p.sold).count();
        int available = total - sold;

        JTextArea stats = new JTextArea("Total products: " + total + "\nSold: " + sold + "\nAvailable: " + available);
        stats.setEditable(false);
        add(stats);

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class AdminPage extends JFrame {
    public AdminPage(ProductStore store) {
        setTitle("Admin Dashboard");
        setSize(400, 300);

        JTextArea adminText = new JTextArea("Admin features under development...");
        adminText.setEditable(false);
        add(adminText);

        setLocationRelativeTo(null);
        setVisible(true);
    }
}