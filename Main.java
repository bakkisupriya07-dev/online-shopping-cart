import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        UserService userService = new UserService();
        ProductService productService = new ProductService();
        CartService cartService = new CartService();

        int loggedInUserId = -1;

        while (true) {
            System.out.println("\n=== Online Shopping Cart ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. View Products");
            System.out.println("4. Add To Cart");
            System.out.println("5. View Cart");
            System.out.println("6. Generate Bill");
            System.out.println("7. Exit");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter email: ");
                    String regEmail = sc.nextLine();
                    System.out.print("Enter password: ");
                    String regPassword = sc.nextLine();
                    userService.registerUser(name, regEmail, regPassword);
                    break;

                case 2:
                    System.out.print("Enter email: ");
                    String loginEmail = sc.nextLine();
                    System.out.print("Enter password: ");
                    String loginPassword = sc.nextLine();
                    loggedInUserId = userService.loginUser(loginEmail, loginPassword);
                    break;

                case 3:
                    productService.viewAllProducts();
                    break;

                case 4:
                    if (loggedInUserId == -1) {
                        System.out.println("Please login first.");
                        break;
                    }

                    System.out.print("Enter product id: ");
                    int productId = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter quantity: ");
                    int quantity = Integer.parseInt(sc.nextLine());

                    if (quantity <= 0) {
                        System.out.println("Quantity must be greater than 0.");
                        break;
                    }

                    // Check stock before adding product to cart.
                    if (productService.isInStock(productId, quantity)) {
                        cartService.addToCart(loggedInUserId, productId, quantity);
                        productService.reduceStock(productId, quantity);
                    } else {
                        System.out.println("Not enough stock available.");
                    }
                    break;

                case 5:
                    if (loggedInUserId == -1) {
                        System.out.println("Please login first.");
                    } else {
                        cartService.viewCart(loggedInUserId);
                    }
                    break;

                case 6:
                    if (loggedInUserId == -1) {
                        System.out.println("Please login first.");
                    } else {
                        double total = cartService.calculateBill(loggedInUserId);
                        System.out.println("Total Bill: " + total);
                    }
                    break;

                case 7:
                    System.out.println("Thank you. Exiting...");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}
