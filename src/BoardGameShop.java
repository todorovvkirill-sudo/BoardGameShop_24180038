import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Properties;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// Курсова работа: магазин за настолни игри.
public class BoardGameShop extends JFrame {
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JLabel status = new JLabel("Готовност за работа");
    private final Properties config = new Properties();

    public BoardGameShop() {
        super("BoardGame Shop - Магазин за настолни игри | Кирил Цветомиров Тодоров | ФН: 24180038");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 560);
        setMinimumSize(new Dimension(790, 420));
        setLocationRelativeTo(null);

        // Таблица, подобно на примера в UI 4 и UI 6.
        String[] columns = {"ID", "Игра", "Категория", "Мин. играчи",
                            "Макс. играчи", "Цена (EUR)", "Наличност"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 3 || column == 4 || column == 6)
                    return Integer.class;
                if (column == 5) return BigDecimal.class;
                return String.class;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(135);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        JLabel title = new JLabel("Каталог на настолните игри");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));
        top.add(title, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JTextField search = new JTextField(22);
        JButton searchButton = new JButton("Търси");
        JButton clearButton = new JButton("Изчисти");
        searchPanel.add(new JLabel("Заглавие / категория:"));
        searchPanel.add(search);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        ActionListener searchAction = e -> {
            String value = search.getText().trim();
            sorter.setRowFilter(value.isEmpty() ? null :
                RowFilter.regexFilter("(?iu)" + Pattern.quote(value), 1, 2));
            updateStatus();
        };
        search.addActionListener(searchAction);
        searchButton.addActionListener(searchAction);
        clearButton.addActionListener(e -> {
            search.setText("");
            sorter.setRowFilter(null);
            updateStatus();
        });
        top.add(searchPanel, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Добави");
        JButton edit = new JButton("Редактирай");
        JButton delete = new JButton("Изтрий");
        JButton refresh = new JButton("Обнови");
        add.addActionListener(e -> showGameForm(false));
        edit.addActionListener(e -> showGameForm(true));
        delete.addActionListener(e -> deleteGame());
        refresh.addActionListener(e -> refreshTable());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);

        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
        setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("Файл");
        JMenuItem exit = new JMenuItem("Изход");
        exit.addActionListener(e -> dispose());
        file.add(exit);

        JMenu games = new JMenu("Игри");
        JMenuItem add = new JMenuItem("Добави игра");
        JMenuItem edit = new JMenuItem("Редактирай игра");
        JMenuItem delete = new JMenuItem("Изтрий игра");
        JMenuItem refresh = new JMenuItem("Обнови таблицата");
        add.addActionListener(e -> showGameForm(false));
        edit.addActionListener(e -> showGameForm(true));
        delete.addActionListener(e -> deleteGame());
        refresh.addActionListener(e -> refreshTable());
        games.add(add);
        games.add(edit);
        games.add(delete);
        games.addSeparator();
        games.add(refresh);
        bar.add(file);
        bar.add(games);
        return bar;
    }

    // JDBC връзка към SQL Server, според UI 5 и UI 7.
   
private Connection connect() throws SQLException {
    config.clear();

    try (Reader input = new InputStreamReader(
            new FileInputStream("database.properties"),
            java.nio.charset.StandardCharsets.UTF_8)) {

        config.load(input);

    } catch (IOException e) {
        throw new SQLException(
            "Не е намерен файл database.properties.", e);
    }

    String url = config.getProperty("url", "");

    return DriverManager.getConnection(url);
}


    // SELECT: извличане на всички записи от базата.
    private void refreshTable() {
        String sql = "SELECT id, title, category, min_players, max_players, price, qty "
                   + "FROM dbo.BoardGames ORDER BY id";
        // Първо събираме данните, за да не изтрием видимата таблица при грешка.
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                rows.add(new Object[] {
                    resultSet.getInt("id"),
                    resultSet.getString("title"),
                    resultSet.getString("category"),
                    resultSet.getInt("min_players"),
                    resultSet.getInt("max_players"),
                    resultSet.getBigDecimal("price"),
                    resultSet.getInt("qty")
                });
            }
            tableModel.setRowCount(0);
            for (Object[] row : rows) tableModel.addRow(row);
            updateStatus();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void updateStatus() {
        status.setText("Показани игри: " + table.getRowCount()
                       + " от " + tableModel.getRowCount());
    }

    private int selectedModelRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Моля, изберете игра от таблицата.");
            return -1;
        }
        return table.convertRowIndexToModel(row);
    }

    // Общ диалогов прозорец за добавяне и редактиране.
    private void showGameForm(boolean edit) {
        int row = edit ? selectedModelRow() : -1;
        if (edit && row == -1) return;
        int id = edit ? (Integer) tableModel.getValueAt(row, 0) : 0;

        JTextField title = new JTextField(20);
        JTextField category = new JTextField(20);
        JTextField minPlayers = new JTextField(20);
        JTextField maxPlayers = new JTextField(20);
        JTextField price = new JTextField(20);
        JTextField qty = new JTextField(20);
        JTextField[] fields = {title, category, minPlayers, maxPlayers, price, qty};
        String[] labels = {"Заглавие:", "Категория:", "Минимум играчи:",
                           "Максимум играчи:", "Цена (EUR):", "Наличност:"};
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < fields.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
            if (edit) fields[i].setText(tableModel.getValueAt(row, i + 1).toString());
        }

        // При грешни данни диалогът се показва отново.
        while (true) {
            int option = JOptionPane.showConfirmDialog(this, form,
                edit ? "Редактиране на игра" : "Добавяне на игра",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (option != JOptionPane.OK_OPTION) return;
            try {
                String name = title.getText().trim();
                String type = category.getText().trim();
                int min = Integer.parseInt(minPlayers.getText().trim());
                int max = Integer.parseInt(maxPlayers.getText().trim());
                BigDecimal amount = new BigDecimal(price.getText().trim().replace(',', '.'));
                int stock = Integer.parseInt(qty.getText().trim());
                validateGame(name, type, min, max, amount, stock);
                saveGame(edit, id, name, type, min, max, amount, stock);
                refreshTable();
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                    e instanceof NumberFormatException ? "Въведете валидни числови стойности." : e.getMessage(),
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                showDatabaseError(e);
                return;
            }
        }
    }

    static void validateGame(String title, String category, int min, int max,
                             BigDecimal price, int qty) {
        if (title.isEmpty() || title.length() > 100)
            throw new IllegalArgumentException("Заглавието трябва да е между 1 и 100 знака.");
        if (category.isEmpty() || category.length() > 60)
            throw new IllegalArgumentException("Категорията трябва да е между 1 и 60 знака.");
        if (min < 1 || max < min)
            throw new IllegalArgumentException("Броят играчи трябва да е положителен, а максимумът да е поне равен на минимума.");
        if (price.signum() < 0 || price.compareTo(new BigDecimal("99999999.99")) > 0
            || price.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Цената трябва да е неотрицателна, с до два десетични знака.");
        if (qty < 0)
            throw new IllegalArgumentException("Наличността не може да е отрицателна.");
    }

    // INSERT и UPDATE: параметризирани SQL заявки.
    private void saveGame(boolean edit, int id, String title, String category,
                          int min, int max, BigDecimal price, int qty) throws SQLException {
        String sql = edit
            ? "UPDATE dbo.BoardGames SET title=?, category=?, min_players=?, max_players=?, price=?, qty=? WHERE id=?"
            : "INSERT INTO dbo.BoardGames (title, category, min_players, max_players, price, qty) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setNString(1, title);
            statement.setNString(2, category);
            statement.setInt(3, min);
            statement.setInt(4, max);
            statement.setBigDecimal(5, price);
            statement.setInt(6, qty);
            if (edit) statement.setInt(7, id);
            if (statement.executeUpdate() == 0)
                throw new SQLException("Записът не е намерен.");
        }
    }

    // DELETE: изтриване на избрания запис по първичен ключ.
    private void deleteGame() {
        int row = selectedModelRow();
        if (row == -1) return;
        int id = (Integer) tableModel.getValueAt(row, 0);
        String title = tableModel.getValueAt(row, 1).toString();
        int answer = JOptionPane.showConfirmDialog(this,
            "Да се изтрие ли играта „" + title + "“?",
            "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM dbo.BoardGames WHERE id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0)
                throw new SQLException("Записът не е намерен.");
            refreshTable();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void showDatabaseError(SQLException e) {
        status.setText("Грешка при работа с SQL Server.");
        JOptionPane.showMessageDialog(this, e.getMessage(),
            "SQL Server - грешка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        // Swing се стартира в нишката за обработка на събития.
        SwingUtilities.invokeLater(() -> {
            BoardGameShop shop = new BoardGameShop();
            shop.setVisible(true);
            shop.refreshTable();
        });
    }
}
