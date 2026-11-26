
import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class Main {

    JFrame frame;
    CardLayout cardLayout;
    JPanel mainPanel;
    JLabel shoppingProgressLabel;
    JProgressBar shoppingProgressBar;

    final Color green = new Color(39, 90, 65);
    final Color cream = new Color(248, 247, 239);

    ArrayList<Recipe> recipes = new ArrayList<>();
    JPanel shoppingItemsPanel;
    ArrayList<String> shoppingItems = new ArrayList<>();
    HashSet<String> purchasedItems = new HashSet<>();
    final String SHOPPING_FILE = "shopping.dat";
    String[] days = {
    "Monday", "Tuesday", "Wednesday",
    "Thursday", "Friday", "Saturday", "Sunday"
    };

    String[] mealTypes = {
    "Breakfast", "Lunch", "Dinner"
    };

    // Stores 7 days x 3 meals
    String[][] weeklyPlan = new String[7][3];

    final String MEAL_PLAN_FILE = "mealplan.dat";

    JComboBox<String>[][] mealBoxes;

    JTextField nameField;
    JComboBox<String> categoryBox;
    JTextArea ingredientsArea;
    JTextArea instructionsArea;
    JTextField searchField;
    JLabel recipeCountLabel;
    JComboBox<String> recipeFilter;

    JPanel recipeCardsPanel;
    JPanel favouritesPanel;

    JLabel totalRecipesLabel;
    JLabel favouriteRecipesLabel;
    
    JLabel todayMealsLabel;
    JLabel shoppingItemsLabel;
    String activePage = "Dashboard";
    JPanel sidebar;


    Recipe editingRecipe = null;

    public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> {

        UIManager.put(
            "ScrollBarUI",
            ModernScrollBarUI.class.getName()
        );

        UIManager.put("ScrollBar.width", 12);

        new Main().createGUI();
    });
}

    // MAIN WINDOW
    void createGUI() {

        frame = new JFrame("MealMate - Food Planner");
        frame.setSize(1100, 700);
        frame.setMinimumSize(new Dimension(850, 600));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        loadRecipesFromFile();
        loadMealPlanFromFile();
        loadShoppingFromFile();

        sidebar = new JPanel();
        sidebar.setBackground(green);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("MealMate");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 26));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(
            BorderFactory.createEmptyBorder(35, 0, 45, 0)
        );
        sidebar.add(logo);

        String[] menu = {
            "Dashboard",
            "All Recipes",
            "Add Recipe",
            "Favourites",
            "Meal Planner",
            "Shopping List"
        };

        for (String item : menu) {

            JButton button = new JButton(item) {

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(getBackground());

        g2.fillRoundRect(
            0, 0, getWidth(), getHeight(), 20, 20
        );

        g2.dispose();

        super.paintComponent(g);
    }
};

        button.setMaximumSize(new Dimension(200, 45));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(
            item.equals(activePage)
                ? new Color(67, 131, 101)
                : green
        );
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        // SIDEBAR HOVER EFFECT
        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(67, 131, 101));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {

                button.setBackground(
                item.equals(activePage)
                    ? new Color(67, 131, 101)
                    : green
                );
            }
        });                     
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));

            button.addActionListener(e -> {
                activePage = item;

            for (Component comp : sidebar.getComponents()) {

            if (comp instanceof JButton) {

        JButton navButton = (JButton) comp;

        navButton.setBackground(
            navButton.getText().equals(activePage)
                ? new Color(67, 131, 101)
                : green
            );
        }
    }

                switch (item) {

                    case "Dashboard" -> {
                        updateDashboard();
                        cardLayout.show(mainPanel, "Dashboard");
                    }

                    case "All Recipes" -> {
                        refreshRecipes();
                        cardLayout.show(mainPanel, "All Recipes");
                    }

                    case "Add Recipe" -> {
                        clearForm();
                        cardLayout.show(mainPanel, "Add Recipe");
                    }

                    case "Favourites" -> {
                        refreshFavourites();
                        cardLayout.show(mainPanel, "Favourites");
                    }

                    case "Meal Planner" -> {
                        refreshMealPlanner();
                        cardLayout.show(mainPanel, "Meal Planner");
                    }

                    case "Shopping List" -> {
                        cardLayout.show(mainPanel, "Shopping List");
                        generateShoppingList();
                    }

                    default ->
                        JOptionPane.showMessageDialog(
                            frame, "Unknown section!"
                        );
                }
            });
        }

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createDashboard(), "Dashboard");
        mainPanel.add(createAllRecipesPanel(), "All Recipes");
        mainPanel.add(createAddRecipePanel(), "Add Recipe");
        mainPanel.add(createFavouritesPanel(), "Favourites");
        mainPanel.add(createMealPlannerPanel(), "Meal Planner");
        mainPanel.add(createShoppingListPanel(), "Shopping List");

        updateDashboard();

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);

       loadRecipesFromFile();
       loadMealPlanFromFile();
       generateShoppingList();
       updateDashboard();
       refreshRecipes();
       refreshFavourites();

       frame.setVisible(true);
    }

    // DASHBOARD
    JPanel createDashboard() {

        JPanel dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(cream);

        JPanel header = new JPanel();
        header.setBackground(cream);
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );
        header.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 20, 30)
        );

        JLabel welcome = new JLabel("Welcome to MealMate!");
        welcome.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
            "Plan your meals. Discover new recipes. Eat better."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(welcome);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        dashboard.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(
            new GridLayout(2, 2, 20, 20)
        );
        content.setBackground(cream);
        content.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 30, 30)
        );

        totalRecipesLabel = addCard(
            content, "Total Recipes", "0"
        );

        favouriteRecipesLabel = addCard(
            content, "Favourite Recipes", "0"
        );

        
        todayMealsLabel = addCard(
            content, "Today's Meals", ""
        );

        todayMealsLabel.setFont(
            new Font("Arial", Font.PLAIN, 18)
        );

        shoppingItemsLabel = addCard(
            content, "Shopping Items", "0"
        );


        dashboard.add(content, BorderLayout.CENTER);

        return dashboard;
    }

    JLabel addCard(JPanel panel, String title, String value) {

        
    JPanel card = new JPanel() {
    @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(Color.WHITE);

            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 30, 30
            );

            g2.dispose();
        }
    };

    card.setOpaque(false);

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );
        card.setBorder(
            BorderFactory.createEmptyBorder(30, 25, 30, 25)
        );

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel number = new JLabel(value);
        number.setFont(new Font("Arial", Font.BOLD, 35));
        number.setForeground(green);

        card.add(heading);
        card.add(Box.createVerticalStrut(15));
        card.add(number);

        panel.add(card);

        return number;
    }

    void updateDashboard() {

        totalRecipesLabel.setText(
            String.valueOf(recipes.size())
        );

        int favourites = 0;

        for (Recipe r : recipes) {
            if (r.favourite) {
                favourites++;
            }
        }

        favouriteRecipesLabel.setText(
            String.valueOf(favourites)
        );

        
 // Detect today's day automatically
        int today = java.time.LocalDate.now()
            .getDayOfWeek().getValue() - 1;

        String breakfast = weeklyPlan[today][0];
        String lunch = weeklyPlan[today][1];
        String dinner = weeklyPlan[today][2];

        if (breakfast == null || breakfast.isEmpty()) {
            breakfast = "Not Planned";
        }

        if (lunch == null || lunch.isEmpty()) {
            lunch = "Not Planned";
        }

        if (dinner == null || dinner.isEmpty()) {
            dinner = "Not Planned";
        }

    todayMealsLabel.setText(
     "<html>"
     + "<b>Breakfast:</b> " + breakfast + "<br><br>"
     + "<b>Lunch:</b> " + lunch + "<br><br>"
     + "<b>Dinner:</b> " + dinner
     + "</html>"
    );

        shoppingItemsLabel.setText(
        String.valueOf(shoppingItems.size())
        );

    }

    // ADD / EDIT RECIPE FORM
    JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(title);
        h.setFont(new Font("Arial", Font.BOLD, 30));
        h.setForeground(green);
        p.add(h);
        p.add(Box.createVerticalStrut(6));
        JLabel sub = new JLabel(subtitle);
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(new Color(95,105,98));
        p.add(sub);
        return p;
    }

    JButton actionButton(String text, boolean primary) {
        JButton b = createRoundedButton(text);
        b.setBackground(primary ? green : new Color(229,239,231));
        b.setForeground(primary ? Color.WHITE : green);
        return b;
    }

    void styleCombo(JComboBox<String> box) {
        box.setFont(new Font("Arial", Font.PLAIN, 14));
        box.setBackground(Color.WHITE);
        box.setForeground(green);
        box.setBorder(BorderFactory.createLineBorder(new Color(215,225,216)));
        box.setCursor(new Cursor(Cursor.HAND_CURSOR));
        box.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow = new JButton("\u25BE");
                arrow.setForeground(green);
                arrow.setBackground(new Color(229,239,231));
                arrow.setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
                arrow.setFocusable(false);
                return arrow;
            }
        });
        box.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list,value,index,selected,focus);
                l.setBorder(BorderFactory.createEmptyBorder(6,9,6,9));
                l.setBackground(selected ? new Color(229,239,231) : Color.WHITE);
                l.setForeground(green);
                return l;
            }
        });
    }

    JScrollPane formArea(JTextArea area, int height) {
        area.setFont(new Font("Arial", Font.PLAIN, 15));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(10,12,10,12));
        area.setBackground(new Color(247,249,246));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(215,225,216)));
        scroll.setPreferredSize(new Dimension(450,height));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE,height));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        return scroll;
    }

    void formCaption(JPanel form, String title, String hint) {
        form.add(createLabel(title));
        JLabel label = new JLabel(hint);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(new Color(95,105,98));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(4));
        form.add(label);
        form.add(Box.createVerticalStrut(7));
    }

    JPanel createAddRecipePanel() {
        JPanel page = new JPanel(new BorderLayout(0,18));
        page.setBackground(cream);
        page.setBorder(BorderFactory.createEmptyBorder(25,30,25,30));
        page.add(pageHeader("Add or Edit Recipe", "Build your personal cookbook, one delicious recipe at a time."), BorderLayout.NORTH);
        JPanel form = roundedPanel(Color.WHITE,26);
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22,26,22,26));
        formCaption(form,"Recipe Name","Give your dish a memorable name.");
        nameField = new JTextField();
        nameField.setFont(new Font("Arial",Font.PLAIN,15));
        nameField.setBackground(new Color(247,249,246));
        nameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(215,225,216)),BorderFactory.createEmptyBorder(9,12,9,12)));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(nameField);
        form.add(Box.createVerticalStrut(16));
        formCaption(form,"Category","Choose the meal type.");
        categoryBox = new JComboBox<>(new String[]{"Breakfast","Lunch","Dinner","Snacks","Dessert"});
        styleCombo(categoryBox);
        categoryBox.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        categoryBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(categoryBox);
        form.add(Box.createVerticalStrut(16));
        formCaption(form,"Ingredients","Enter one ingredient per line for your shopping list.");
        ingredientsArea = new JTextArea();
        form.add(formArea(ingredientsArea,100));
        form.add(Box.createVerticalStrut(16));
        formCaption(form,"Cooking Instructions","Describe the preparation step by step.");
        instructionsArea = new JTextArea();
        form.add(formArea(instructionsArea,120));
        form.add(Box.createVerticalStrut(20));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton save = actionButton("Save Recipe",true);
        save.addActionListener(e -> saveRecipe());
        JButton reset = actionButton("Clear Form",false);
        reset.addActionListener(e -> clearForm());
        buttons.add(save); buttons.add(reset);
        form.add(buttons);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(cream);
        wrapper.add(form,BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        page.add(scroll,BorderLayout.CENTER);
        return page;
    }

    JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    // SAVE OR UPDATE RECIPE
    void saveRecipe() {

        String name = nameField.getText().trim();
        String category =
            (String) categoryBox.getSelectedItem();
        String ingredients =
            ingredientsArea.getText().trim();
        String instructions =
            instructionsArea.getText().trim();

        if (name.isEmpty() ||
            ingredients.isEmpty() ||
            instructions.isEmpty()) {

            JOptionPane.showMessageDialog(
                frame,
                "Please fill in all the fields!",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (editingRecipe == null) {

            Recipe recipe = new Recipe(
                name, category, ingredients, instructions
            );
            recipes.add(recipe);

            JOptionPane.showMessageDialog(
                frame, "Recipe added successfully!"
            );

        } else {

            editingRecipe.name = name;
            editingRecipe.category = category;
            editingRecipe.ingredients = ingredients;
            editingRecipe.instructions = instructions;

            JOptionPane.showMessageDialog(
                frame, "Recipe updated successfully!"
            );
        }

        saveRecipesToFile();
        clearForm();
        saveRecipesToFile();
        updateDashboard();
        refreshRecipes();
        refreshFavourites();
        selectRecipePage("All Recipes");
    }

    void clearForm() {

        editingRecipe = null;

        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        ingredientsArea.setText("");
        instructionsArea.setText("");
    }

    // ALL RECIPES SCREEN
    JPanel createAllRecipesPanel() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(cream);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("All Recipes");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(green);
        JLabel subtitle = new JLabel("Explore and manage your personal recipe collection.");
        subtitle.setForeground(new Color(95, 105, 98));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        top.add(heading);
        top.add(Box.createVerticalStrut(6));
        top.add(subtitle);
        top.add(Box.createVerticalStrut(18));
        JPanel tools = new JPanel(new BorderLayout(12, 0));
        tools.setOpaque(false);
        tools.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel search = roundedPanel(Color.WHITE, 18);
        search.setLayout(new BorderLayout(10, 0));
        search.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel searchLabel = new JLabel("Search");
        searchLabel.setForeground(green);
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 15));
        searchField.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        searchField.setToolTipText("Search by name, category or ingredient");
        search.add(searchLabel, BorderLayout.WEST);
        search.add(searchField, BorderLayout.CENTER);
        recipeFilter = new JComboBox<>(new String[]{"All categories", "Breakfast", "Lunch", "Dinner", "Snacks", "Dessert"});
        recipeFilter.setFont(new Font("Arial", Font.PLAIN, 14));
        recipeFilter.setBackground(Color.WHITE);
        tools.add(search, BorderLayout.CENTER);
        tools.add(recipeFilter, BorderLayout.EAST);
        top.add(tools);
        top.add(Box.createVerticalStrut(12));
        recipeCountLabel = new JLabel();
        recipeCountLabel.setForeground(new Color(95, 105, 98));
        top.add(recipeCountLabel);
        page.add(top, BorderLayout.NORTH);
        recipeCardsPanel = new JPanel();
        recipeCardsPanel.setBackground(cream);
        recipeCardsPanel.setLayout(new BoxLayout(recipeCardsPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(recipeCardsPanel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        page.add(scroll, BorderLayout.CENTER);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshRecipes(); }
            public void removeUpdate(DocumentEvent e) { refreshRecipes(); }
            public void changedUpdate(DocumentEvent e) { refreshRecipes(); }
        });
        recipeFilter.addActionListener(e -> refreshRecipes());
        refreshRecipes();
        return page;
    }

    void refreshRecipes() {
        if (recipeCardsPanel == null) return;
        recipeCardsPanel.removeAll();
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String filter = (String) recipeFilter.getSelectedItem();
        int count = 0;
        for (Recipe r : recipes) {
            boolean matches = r.name.toLowerCase(Locale.ROOT).contains(query)
                || r.category.toLowerCase(Locale.ROOT).contains(query)
                || r.ingredients.toLowerCase(Locale.ROOT).contains(query);
            if (matches && ("All categories".equals(filter) || r.category.equals(filter))) {
                recipeCardsPanel.add(createRecipeCard(r));
                recipeCardsPanel.add(Box.createVerticalStrut(14));
                count++;
            }
        }
        recipeCountLabel.setText(count + " of " + recipes.size() + " recipes");
        if (count == 0) {
            JLabel empty = new JLabel(recipes.isEmpty() ? "No recipes yet. Add your first recipe!" : "No matching recipes. Try another search or category.");
            empty.setFont(new Font("Arial", Font.PLAIN, 16));
            empty.setForeground(green);
            empty.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
            recipeCardsPanel.add(empty);
        }
        recipeCardsPanel.revalidate();
        recipeCardsPanel.repaint();
    }

    JPanel roundedPanel(Color color, int radius) {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    JButton createRoundedButton(String text) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? getBackground().darker() : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        return button;
    }

    JPanel recipeDetail(String title, String value) {
        JPanel section = roundedPanel(new Color(247, 249, 246), 16);
        section.setLayout(new BorderLayout(0, 7));
        section.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel label = new JLabel(title);
        label.setForeground(green);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        JTextArea text = new JTextArea(value, 4, 12);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(new Font("Arial", Font.PLAIN, 14));
        text.setForeground(new Color(55, 65, 58));
        text.setBackground(new Color(247, 249, 246));
        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        section.add(label, BorderLayout.NORTH);
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    JPanel createRecipeCard(Recipe recipe) {
        JPanel card = roundedPanel(Color.WHITE, 26);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setPreferredSize(new Dimension(500, 260));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setOpaque(false);
        JLabel name = new JLabel(recipe.name);
        name.setFont(new Font("Arial", Font.BOLD, 23));
        name.setForeground(green);
        name.setToolTipText(recipe.name);
        header.add(name, BorderLayout.CENTER);
        JLabel heart = new JLabel(recipe.favourite ? "\u2665" : "\u2661");
        heart.setFont(new Font("Dialog", Font.PLAIN, 25));
        heart.setForeground(recipe.favourite ? new Color(184, 50, 50) : green);
        header.add(heart, BorderLayout.EAST);
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        JPanel badge = roundedPanel(new Color(229, 239, 231), 18);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 11, 4, 11));
        JLabel category = new JLabel(recipe.category);
        category.setFont(new Font("Arial", Font.BOLD, 12));
        category.setForeground(green);
        badge.add(category);
        badgeRow.add(badge);
        header.add(badgeRow, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);
        JPanel details = new JPanel(new GridLayout(1, 2, 12, 0));
        details.setOpaque(false);
        details.add(recipeDetail("Ingredients", recipe.ingredients));
        details.add(recipeDetail("Cooking Instructions", recipe.instructions));
        card.add(details, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        JButton editButton = createRoundedButton("Edit");
        editButton.setBackground(green);
        editButton.setForeground(Color.WHITE);
        JButton deleteButton = createRoundedButton("Delete");
        deleteButton.setBackground(new Color(252, 232, 230));
        deleteButton.setForeground(new Color(160, 40, 40));
        JButton favouriteButton = createRoundedButton(recipe.favourite ? "Remove Favourite" : "Add Favourite");
        favouriteButton.setBackground(new Color(229, 239, 231));
        favouriteButton.setForeground(green);
        editButton.addActionListener(e -> editRecipe(recipe));
        deleteButton.addActionListener(e -> deleteRecipe(recipe));
        favouriteButton.addActionListener(e -> toggleFavourite(recipe));
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(favouriteButton);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    void selectRecipePage(String page) {
        activePage = page;
        for (Component component : sidebar.getComponents()) {
            if (component instanceof JButton button) {
                button.setBackground(button.getText().equals(page) ? new Color(67, 131, 101) : green);
            }
        }
        cardLayout.show(mainPanel, page);
    }

    void editRecipe(Recipe recipe) {

        editingRecipe = recipe;

        nameField.setText(recipe.name);
        categoryBox.setSelectedItem(recipe.category);
        ingredientsArea.setText(recipe.ingredients);
        instructionsArea.setText(recipe.instructions);

        selectRecipePage("Add Recipe");
    }

    
    void deleteRecipe(Recipe recipe) {

        int choice = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to delete "
                + recipe.name + "?",
            "Delete Recipe",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            recipes.remove(recipe);
            saveRecipesToFile();

            updateDashboard();
            refreshRecipes();
            refreshFavourites();

            JOptionPane.showMessageDialog(
                frame, "Recipe deleted successfully!"
            );
        }
    }

    
    void toggleFavourite(Recipe recipe) {

        recipe.favourite = !recipe.favourite;
        saveRecipesToFile();

        updateDashboard();
        refreshRecipes();
        refreshFavourites();
    }

    
    JPanel createFavouritesPanel() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(cream);
        page.setBorder(
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        JLabel heading = new JLabel("Favourite Recipes");
        heading.setFont(new Font("Arial", Font.BOLD, 28));

        page.add(heading, BorderLayout.NORTH);

        favouritesPanel = new JPanel();
        favouritesPanel.setBackground(cream);
        favouritesPanel.setLayout(
            new BoxLayout(favouritesPanel, BoxLayout.Y_AXIS)
        );

        JScrollPane scroll =
            new JScrollPane(favouritesPanel);

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    void refreshFavourites() {

        if (favouritesPanel == null) {
            return;
        }

        favouritesPanel.removeAll();

        int count = 0;

        for (Recipe r : recipes) {

            if (r.favourite) {
                favouritesPanel.add(createRecipeCard(r));
                favouritesPanel.add(
                    Box.createVerticalStrut(15)
                );
                count++;
            }
        }

        if (count == 0) {

            JLabel empty = new JLabel(
                "No favourite recipes yet!"
            );
            empty.setFont(
                new Font("Arial", Font.PLAIN, 16)
            );
            favouritesPanel.add(empty);
        }

        favouritesPanel.revalidate();
        favouritesPanel.repaint();
    }

    
    void saveRecipesToFile() {

        try (ObjectOutputStream output =
                new ObjectOutputStream(
                    new FileOutputStream("recipes.dat")
                )) {

            output.writeObject(recipes);

            System.out.println("Recipes saved successfully!");

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                frame,
                "Error saving recipes: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    
    void loadRecipesFromFile() {

        File file = new File("recipes.dat");

        // First launch: file does not exist yet
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream input =
                new ObjectInputStream(
                    new FileInputStream(file)
                )) {

            Object data = input.readObject();

            if (data instanceof ArrayList<?> loaded) {

                ArrayList<Recipe> restored = new ArrayList<>();

                for (Object item : loaded) {

                    if (!(item instanceof Recipe recipe)) {
                        throw new IOException(
                            "Invalid recipe data in file."
                        );
                    }

                    restored.add(recipe);
                }

                recipes = restored;

                System.out.println(
                    "Recipes loaded successfully!"
                );

            } else {
                throw new IOException(
                    "Invalid recipe file format."
                );
            }

        } catch (IOException | ClassNotFoundException e) {

            JOptionPane.showMessageDialog(
                frame,
                "Could not load recipes: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


@SuppressWarnings("unchecked")
JPanel createMealPlannerPanel() {
        JPanel page = new JPanel(new BorderLayout(0,18));
        page.setBackground(cream);
        page.setBorder(BorderFactory.createEmptyBorder(25,30,25,30));
        page.add(pageHeader("Weekly Meal Planner","Organise your breakfast, lunch and dinner for the entire week."),BorderLayout.NORTH);
        JPanel table = roundedPanel(Color.WHITE,26);
        table.setLayout(new GridLayout(8,1,0,7));
        table.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        JPanel headings = roundedPanel(green,14);
        headings.setLayout(new GridLayout(1,4,8,0));
        for (String title : new String[]{"Day","Breakfast","Lunch","Dinner"}) {
            JLabel label = new JLabel(title,SwingConstants.CENTER);
            label.setFont(new Font("Arial",Font.BOLD,14));
            label.setForeground(Color.WHITE);
            headings.add(label);
        }
        table.add(headings);
        mealBoxes = (JComboBox<String>[][]) new JComboBox[7][3];
        int today = java.time.LocalDate.now().getDayOfWeek().getValue()-1;
        for(int i=0;i<7;i++) {
            JPanel row = roundedPanel(i==today ? new Color(221,239,225) : new Color(247,249,246),14);
            row.setLayout(new GridLayout(1,4,8,0));
            row.setBorder(BorderFactory.createEmptyBorder(5,8,5,8));
            JLabel day = new JLabel(days[i]+(i==today ? "  (Today)" : ""));
            day.setFont(new Font("Arial",Font.BOLD,13));
            day.setForeground(green);
            row.add(day);
            for(int j=0;j<3;j++) {
                JComboBox<String> box = new JComboBox<>();
                box.addItem("Select Recipe");
                styleCombo(box);
                box.setPrototypeDisplayValue("Select Recipe");
                mealBoxes[i][j]=box;
                row.add(box);
            }
            table.add(row);
        }
        table.setPreferredSize(new Dimension(560,420));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(cream);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        page.add(scroll,BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));
        bottom.setOpaque(false);
        JButton save = actionButton("Save Weekly Plan",true);
        save.addActionListener(e -> saveWeeklyPlan());
        bottom.add(save);
        page.add(bottom,BorderLayout.SOUTH);
        return page;
    }

    void refreshMealPlanner() {

    for (int i = 0; i < 7; i++) {
        for (int j = 0; j < 3; j++) {

            JComboBox<String> box = mealBoxes[i][j];
            String selected = weeklyPlan[i][j];

            box.removeAllItems();
            box.addItem("Select Recipe");

            for (Recipe recipe : recipes) {
                box.addItem(recipe.name);
            }

            if (selected != null) {
                box.setSelectedItem(selected);
            } else {
                box.setSelectedIndex(0);
            }
        }
    }
}

// SAVE WEEKLY PLAN IN MEMORY
void saveWeeklyPlan() {

    for (int i = 0; i < 7; i++) {
        for (int j = 0; j < 3; j++) {

            String selected =
                (String) mealBoxes[i][j].getSelectedItem();

            if (selected == null ||
                selected.equals("Select Recipe")) {

                weeklyPlan[i][j] = null;

            } else {
                weeklyPlan[i][j] = selected;
            }
        }
    }
    saveMealPlanToFile();
    generateShoppingList();
    updateDashboard();
    JOptionPane.showMessageDialog(
        frame,
        "Weekly meal plan saved successfully!"
    );
}


    // SAVE WEEKLY MEAL PLAN TO FILE
    void saveMealPlanToFile() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(MEAL_PLAN_FILE))) {

            out.writeObject(weeklyPlan);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                frame,
                "Error saving meal plan: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // LOAD WEEKLY MEAL PLAN FROM FILE
    void loadMealPlanFromFile() {

        File file = new File(MEAL_PLAN_FILE);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(file))) {

            Object data = in.readObject();

            if (data instanceof String[][]) {

                String[][] loadedPlan = (String[][]) data;

                if (loadedPlan.length == 7) {
                    weeklyPlan = loadedPlan;
                }
            }

        } catch (IOException | ClassNotFoundException e) {

            JOptionPane.showMessageDialog(
                frame,
                "Error loading meal plan: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }



    // CREATE SHOPPING LIST SCREEN
    JPanel createShoppingListPanel() {
        JPanel page = new JPanel(new BorderLayout(0,16));
        page.setBackground(cream);
        page.setBorder(BorderFactory.createEmptyBorder(25,30,25,30));
        JPanel top = new JPanel(new BorderLayout(0,16));
        top.setOpaque(false);
        top.add(pageHeader("Shopping List","Everything you need for your planned meals."),BorderLayout.NORTH);
        JPanel progress = roundedPanel(Color.WHITE,24);
        progress.setLayout(new BorderLayout(0,12));
        progress.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));
        shoppingProgressLabel = new JLabel("0 / 0 items purchased");
        shoppingProgressLabel.setFont(new Font("Arial",Font.BOLD,15));
        shoppingProgressLabel.setForeground(green);
        progress.add(shoppingProgressLabel,BorderLayout.NORTH);
        shoppingProgressBar = new JProgressBar(0,100) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(), h=getHeight();
                g2.setColor(new Color(229,239,231));
                g2.fillRoundRect(0,0,w,h,h,h);
                int fill=(int)(w*getPercentComplete());
                g2.setColor(green);
                if(fill>0) g2.fillRoundRect(0,0,fill,h,h,h);
                g2.dispose();
            }
        };
        shoppingProgressBar.setPreferredSize(new Dimension(200,14));
        shoppingProgressBar.setOpaque(false);
        shoppingProgressBar.setBorderPainted(false);
        progress.add(shoppingProgressBar,BorderLayout.CENTER);
        top.add(progress,BorderLayout.CENTER);
        page.add(top,BorderLayout.NORTH);
        shoppingItemsPanel = new JPanel();
        shoppingItemsPanel.setBackground(cream);
        shoppingItemsPanel.setLayout(new BoxLayout(shoppingItemsPanel,BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(shoppingItemsPanel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        page.add(scroll,BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        bottom.setOpaque(false);
        JButton clear = actionButton("Reset Purchased",false);
        clear.addActionListener(e -> clearPurchasedItems());
        JButton generate = actionButton("Generate Shopping List",true);
        generate.addActionListener(e -> generateShoppingList());
        bottom.add(clear); bottom.add(generate);
        page.add(bottom,BorderLayout.SOUTH);
        return page;
    }

    // GENERATE INGREDIENTS FROM WEEKLY MEAL PLAN
    void generateShoppingList() {

        shoppingItems.clear();

        // Avoid duplicate ingredient lines
        java.util.LinkedHashSet<String> uniqueItems =
            new java.util.LinkedHashSet<>();

        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 3; j++) {

                String plannedRecipe = weeklyPlan[i][j];

                if (plannedRecipe == null) {
                    continue;
                }

                for (Recipe recipe : recipes) {

                    if (recipe.name.equalsIgnoreCase(
                            plannedRecipe)) {

                        String[] ingredients =
                            recipe.ingredients.split("\\R");

                        for (String ingredient : ingredients) {

                            String item = ingredient.trim();

                            if (!item.isEmpty()) {
                                uniqueItems.add(item);
                            }
                        }

                        break;
                    }
                }
            }
        }

        shoppingItems.addAll(uniqueItems);

        refreshShoppingList();
        updateShoppingProgress();
    }


void clearPurchasedItems() {

    int choice = JOptionPane.showConfirmDialog(
        frame,
        "Are you sure you want to clear all purchased items?",
        "Clear Purchased Items",
        JOptionPane.YES_NO_OPTION
    );

    if (choice == JOptionPane.YES_OPTION) {

        purchasedItems.clear();

        saveShoppingToFile();
        refreshShoppingList();
        updateShoppingProgress();

        JOptionPane.showMessageDialog(
            frame,
            "All purchased items have been unchecked!"
        );
    }
}


    // DISPLAY SHOPPING ITEMS WITH CHECKBOXES
    void refreshShoppingList() {
        shoppingItemsPanel.removeAll();
        if(shoppingItems.isEmpty()) {
            JLabel empty = new JLabel("No ingredients yet. Plan your meals first!");
            empty.setForeground(green);
            empty.setBorder(BorderFactory.createEmptyBorder(20,10,20,10));
            shoppingItemsPanel.add(empty);
        }
        for(String item : shoppingItems) {
            boolean done = purchasedItems.contains(item);
            JPanel row = roundedPanel(done ? new Color(229,239,231) : Color.WHITE,18);
            row.setLayout(new BorderLayout(10,0));
            row.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE,52));
            JCheckBox check = new JCheckBox(item,done);
            check.setOpaque(false);
            check.setCursor(new Cursor(Cursor.HAND_CURSOR));
            check.setForeground(done ? new Color(100,120,105) : green);
            Font font = new Font("Arial",Font.PLAIN,15);
            if(done) font = font.deriveFont(Collections.singletonMap(java.awt.font.TextAttribute.STRIKETHROUGH,java.awt.font.TextAttribute.STRIKETHROUGH_ON));
            check.setFont(font);
            JLabel status = new JLabel(done ? "Purchased" : "To buy");
            status.setForeground(new Color(95,105,98));
            status.setFont(new Font("Arial",Font.PLAIN,12));
            check.addActionListener(e -> {
                if(check.isSelected()) purchasedItems.add(item); else purchasedItems.remove(item);
                saveShoppingToFile();
                refreshShoppingList();
                updateShoppingProgress();
            });
            row.add(check,BorderLayout.CENTER);
            row.add(status,BorderLayout.EAST);
            shoppingItemsPanel.add(row);
            shoppingItemsPanel.add(Box.createVerticalStrut(8));
        }
        shoppingItemsPanel.revalidate();
        shoppingItemsPanel.repaint();
    }

    // SAVE PURCHASED SHOPPING ITEMS
    void saveShoppingToFile() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(SHOPPING_FILE))) {

            out.writeObject(purchasedItems);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                frame,
                "Error saving shopping items: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // LOAD PURCHASED SHOPPING ITEMS
    void loadShoppingFromFile() {

        File file = new File(SHOPPING_FILE);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(file))) {

            Object data = in.readObject();

            if (data instanceof HashSet<?>) {

                HashSet<?> loadedItems = (HashSet<?>) data;

                purchasedItems.clear();

                for (Object item : loadedItems) {
                    if (item instanceof String) {
                        purchasedItems.add((String) item);
                    }
                }
            }

        } catch (IOException | ClassNotFoundException e) {

            JOptionPane.showMessageDialog(
                frame,
                "Error loading shopping items: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    void updateShoppingProgress() {
        int total=shoppingItems.size(), purchased=0;
        for(String item:shoppingItems) if(purchasedItems.contains(item)) purchased++;
        int percentage=total==0 ? 0 : purchased*100/total;
        shoppingProgressLabel.setText(purchased+" / "+total+" purchased   |   "+(total-purchased)+" remaining   |   "+percentage+"%");
        shoppingProgressBar.setValue(percentage);
    }

    public static class ModernScrollBarUI
        extends BasicScrollBarUI {
            public static javax.swing.plaf.ComponentUI createUI(
        JComponent c) {

    return new ModernScrollBarUI();
}

    @Override
    protected void configureScrollBarColors() {
        thumbColor = new Color(99, 147, 123);
        trackColor = new Color(226, 233, 226);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createZeroButton();
    }

    private JButton createZeroButton() {

        JButton button = new JButton();

        Dimension zero = new Dimension(0, 0);

        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);

        return button;
    }

    @Override
    protected void paintTrack(
            Graphics g, JComponent c, Rectangle bounds) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(trackColor);

        g2.fillRoundRect(
            bounds.x + 2,
            bounds.y + 2,
            bounds.width - 4,
            bounds.height - 4,
            10, 10
        );

        g2.dispose();
    }

    @Override
    protected void paintThumb(
            Graphics g, JComponent c, Rectangle bounds) {

        if (bounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(isThumbRollover()
            ? new Color(39, 90, 65)
            : thumbColor);

        g2.fillRoundRect(
            bounds.x + 2,
            bounds.y + 2,
            bounds.width - 4,
            bounds.height - 4,
            10, 10
        );

        g2.dispose();
    }
}
    static class Recipe implements Serializable {

    private static final long serialVersionUID = 1L;

        String name;
        String category;
        String ingredients;
        String instructions;

        boolean favourite = false;

        Recipe(
            String name,
            String category,
            String ingredients,
            String instructions
        ) {
            this.name = name;
            this.category = category;
            this.ingredients = ingredients;
            this.instructions = instructions;
        }
    }
}
