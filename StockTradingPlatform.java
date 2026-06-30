import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

class Stock {
    private final String symbol;
    private final String name;
    private double currPrice;// Current market price

    public Stock(String symbol, String name, double currPrice) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.currPrice = currPrice;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getCurrPrice() { return currPrice; }
    
    public void setCurrPrice(double currPrice) { 
        this.currPrice = currPrice; 
    }
}

class Transaction {
    private final String type;
    private final String sSymbol;// Stock Symbol
    private final int qty;// Quantity of shares
    private final double pps; // Price per share

    public Transaction(String type, String sSymbol, int qty, double pps) {
        this.type = type;
        this.sSymbol = sSymbol;
        this.qty = qty;
        this.pps = pps;
    }

    public String toString() {
        return String.format("%-6s | %-6s | Qty: %-4d | Price: $%-7.2f | Total: $%.2f", 
                type, sSymbol, qty, pps, (qty * pps));
    }
}

class Portfolio {
    private final Map<String, Integer> holdings = new HashMap<>();
    private final ArrayList<Transaction> transHistory = new ArrayList<>();// List of all buy/sell transactions

    public Map<String, Integer> getHoldings() { return holdings; }
    public ArrayList<Transaction> getTransHistory() { return transHistory; }

    public void buyStock(String symbol, int qty, double price) {
        holdings.put(symbol, holdings.getOrDefault(symbol, 0) + qty);
        transHistory.add(new Transaction("BUY", symbol, qty, price));
    }

    public boolean sellStock(String symbol, int qty, double price) {
        int currOwned = holdings.getOrDefault(symbol, 0);
        if (currOwned >= qty) {
            int newQty = currOwned - qty;
            if (newQty == 0) {
                holdings.remove(symbol);
            } else {
                holdings.put(symbol, newQty);
            }
            transHistory.add(new Transaction("SELL", symbol, qty, price));
            return true;
        }
        return false; // Not enough shares to sell
    }
}

class User {
    private final String username;
    private double bal;// User's cash balance
    private final Portfolio ptf;// portfolio

    public User(String username, double initBal) {
        this.username = username;
        this.bal = initBal;
        this.ptf = new Portfolio();
    }

    public String getUsername() { return username; }
    public double getBal() { return bal; }
    public Portfolio getptf() { return ptf; }

    public void deductBal(double amt) { this.bal -= amt; }
    public void addBal(double amt) { this.bal += amt; }
    public void setBal(double bal) { this.bal = bal; }
}

class MarketEngine {
    private final Map<String, Stock> mStocks = new HashMap<>();// market stocks

    public MarketEngine() {
        addStock(new Stock("AAPL", "Apple Inc.", 175.50));
        addStock(new Stock("GOOG", "Google.com Inc.", 150.25));
        addStock(new Stock("TSLA", "Tesla Inc.", 180.10));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 178.00));
        addStock(new Stock("MSFT", "Microsoft Corp.", 420.30));
    }

    public void addStock(Stock stock) {
        mStocks.put(stock.getSymbol(), stock);
    }

    public Map<String, Stock> getMStocks() { return mStocks; }

    public void shiftMarketPrices() {
        for (Stock stock : mStocks.values()) {
            double chPercent = (Math.random() * 4 - 2) / 100;// Random change between -2% and +2% 
            double newPrice = stock.getCurrPrice() * (1 + chPercent);       
            stock.setCurrPrice(Math.round(newPrice * 100.0) / 100.0);
        }
    }
}

public class StockTradingPlatform {
    private static final String SAVE_FILE = "portfolio_data.txt";
    private static final MarketEngine market = new MarketEngine();
    private static User user;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("====== WELCOME TO LKR TRADING CO. ======");
        
        System.out.print("Enter your username: ");
        String username = sc.nextLine().trim();
        
        user = new User(username, 10000.00);
        loadUserData();

        boolean run = true;
        while (run) {
            market.shiftMarketPrices();
            System.out.println("\n========================================");
            System.out.printf(" USER: %-15s | CASH BALANCE: $%.2f\n", user.getUsername(), user.getBal());
            System.out.println("========================================");
            System.out.println("1. View Live Market Quotes");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View My Portfolio Performance");
            System.out.println("5. View Order History logs");
            System.out.println("6. Save & Exit");
            System.out.print("Select an option: ");

            String input = sc.nextLine();
            switch (input) {
                case "1" : displayMarket();break;
                case "2" : handleBuy(sc);break;
                case "3" : extracted(sc);break;
                case "4" : displayPortfolioPerformance();break;
                case "5" : displayOrderHistory();break;
                case "6" : {
                    saveUserData();
                    System.out.println("Data saved successfully. Happy trading!");
                    run = false;
                    break;
                }
                default : System.out.println("Invalid selection. Try again.");
                break;
            }
        }
        sc.close();
    }

    private static void extracted(Scanner sc) {
        handleSell(sc);
    }

    private static void displayMarket() {
        System.out.println("\n--- LIVE MARKET DATA ---");
        System.out.printf("%-8s %-20s %-10s\n", "Ticker", "Company", "Price");
        System.out.println("----------------------------------------");
        for (Stock s : market.getMStocks().values()) {
            System.out.printf("%-8s %-20s $%-10.2f\n", s.getSymbol(), s.getName(), s.getCurrPrice());
        }
    }

    private static void handleBuy(Scanner sc) {
        System.out.print("Enter Stock Ticker to BUY: ");
        String symbol = sc.nextLine().toUpperCase();
        if (!market.getMStocks().containsKey(symbol)) {
            System.out.println("Stock symbol not found.");
            return;
        }

        Stock stock = market.getMStocks().get(symbol);
        System.out.print("Enter Quantity: ");
        try {
            int qty = Integer.parseInt(sc.nextLine());
            if (qty <= 0) {
                System.out.println("Quantity must be greater than 0.");
                return;
            }
            double tCost = qty * stock.getCurrPrice();
            if (tCost > user.getBal()) {
                System.out.printf("Insufficient funds. Cost: $%,.2f | Available: $%,.2f\n", tCost, user.getBal());
                return;
            }

            user.deductBal(tCost);
            user.getptf().buyStock(symbol, qty, stock.getCurrPrice());
            System.out.printf("Successfully bought %d shares of %s at $%.2f each.\n", qty, symbol, stock.getCurrPrice());
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric quantity format.");
        }
    }

    private static void handleSell(Scanner sc) {
        System.out.print("Enter Stock Ticker to SELL: ");
        String symbol = sc.nextLine().toUpperCase();
        
        Integer ownQty = user.getptf().getHoldings().get(symbol);
        if (ownQty == null || ownQty == 0) {
            System.out.println("You do not own shares of this stock.");
            return;
        }

        System.out.printf("You currently own %d shares of %s.\n", ownQty, symbol);
        System.out.print("Enter Quantity to Sell: ");
        try {
            int qty = Integer.parseInt(sc.nextLine());
            if (qty <= 0) {
                System.out.println("Quantity must be greater than 0.");
                return;
            }

            Stock stock = market.getMStocks().get(symbol);
            double revenue = qty * stock.getCurrPrice();

            if (user.getptf().sellStock(symbol, qty, stock.getCurrPrice())) {
                user.addBal(revenue);
                System.out.printf("Successfully sold %d shares of %s at $%.2f each.\n", qty, symbol, stock.getCurrPrice());
            } else {
                System.out.println("Trade Rejected: Insufficient shares owned.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric quantity format.");
        }
    }

    private static void displayPortfolioPerformance() {
        System.out.println("\n--- PORTFOLIO SUMMARY ---");
        Map<String, Integer> holdings = user.getptf().getHoldings();
        if (holdings.isEmpty()) {
            System.out.println("Your portfolio is currently empty.");
            return;
        }

        System.out.printf("%-8s %-10s %-12s %-12s\n", "Ticker", "Shares", "Live Price", "Total Value");
        System.out.println("-------------------------------------------------");
        double totalPortfolioValue = 0;

        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String sym = entry.getKey();
            int qty = entry.getValue();
            double livePrice = market.getMStocks().get(sym).getCurrPrice();
            double assetValue = qty * livePrice;
            totalPortfolioValue += assetValue;

            System.out.printf("%-8s %-10d $%-11.2f $%-11.2f\n", sym, qty, livePrice, assetValue);
        }
        System.out.println("-------------------------------------------------");
        System.out.printf("Total Equity Holdings: $%,.2f\n", totalPortfolioValue);
        System.out.printf("Liquid Cash Balance:   $%,.2f\n", user.getBal());
        System.out.printf("Total Net Assets:      $%,.2f\n", (totalPortfolioValue + user.getBal()));
    }

    private static void displayOrderHistory() {
        System.out.println("\n--- COMPLETED TRANSACTIONS LOG ---");
        ArrayList<Transaction> logs = user.getptf().getTransHistory();
        if (logs.isEmpty()) {
            System.out.println("No transaction records found.");
            return;
        }
        for (Transaction t : logs) {
            System.out.println(t);
        }
    }

    private static void saveUserData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SAVE_FILE))) {
            writer.println(user.getBal());
            for (Map.Entry<String, Integer> entry : user.getptf().getHoldings().entrySet()) {
                writer.println(entry.getKey() + "," + entry.getValue());
            }
        } catch (IOException e) {
            System.out.println("Warning: Error occurred while auto-saving files.");
        }
    }

    private static void loadUserData() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String balanceLine = reader.readLine();
            if (balanceLine != null) {
                user.setBal(Double.parseDouble(balanceLine));
            }
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] segments = line.split(",");
                if (segments.length == 2) {
                    String symbol = segments[0];
                    int qty = Integer.parseInt(segments[1]);
                    user.getptf().getHoldings().put(symbol, qty);
                }
            }
            System.out.println("Previous profile recovered from local backup database.");
        } catch (IOException | NumberFormatException e) {
            System.out.println("Warning: System backup file corrupted. Generating a clean account config.");
        }
    }
}