import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ReservationSystem extends JFrame {

    String url;
    String user;
    String password;

    JTextField clientField, dateField;
    JComboBox<String> serviceBox, timeBox;
    JTable table;
    DefaultTableModel model;

    LocalDate selectedDate = LocalDate.now();

    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public ReservationSystem() {

        setTitle("RESERVE - Резервации");
        setSize(1050, 750);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        loadDatabaseConfig();

        createMenu();

        // Заглавие
        JLabel title = new JLabel(
                "RESERVE - Система за резервации",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        // Основен панел
        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);

        // Форма
        JPanel form = new JPanel(new GridLayout(5, 2, 15, 15));

        form.setBorder(BorderFactory.createEmptyBorder(15, 25, 20, 25));

        Font labelFont = new Font("Arial", Font.BOLD, 16);
        Font fieldFont = new Font("Arial", Font.PLAIN, 16);
        Font buttonFont = new Font("Arial", Font.BOLD, 15);

        clientField = new JTextField();
        clientField.setFont(fieldFont);

        // Услуги
        String[] services = {
                "Консултация",
                "Среща",
                "Обслужване",
                "Поддръжка",
                "Ремонт",
                "Почистване",
                "Преглед",
                "Масаж",
                "Фризьорска услуга",
                "Маникюр",
                "Педикюр",
                "Тренировка",
                "Фотоуслуга",
                "Наем на зала",
                "Наем на оборудване",
                "Доставка",
                "Монтаж",
                "Обучение",
                "Презентация",
                "Друга услуга"
        };

        serviceBox = new JComboBox<>(services);
        serviceBox.setFont(fieldFont);

        // Дата
        dateField = new JTextField(selectedDate.format(formatter));
        dateField.setEditable(false);
        dateField.setFont(fieldFont);

        JButton calendarButton = new JButton("Избери дата");
        calendarButton.setFont(buttonFont);
        calendarButton.setPreferredSize(new Dimension(190, 45));
        calendarButton.addActionListener(e -> openCalendar());

        JPanel datePanel = new JPanel(new BorderLayout(5, 0));

        datePanel.add(dateField, BorderLayout.CENTER);
        datePanel.add(calendarButton, BorderLayout.EAST);

        // Часове
        timeBox = new JComboBox<>();

        for (int h = 9; h <= 18; h++) {
            for (int m = 0; m < 60; m += 15) {
                if (h == 18 && m > 0) break;
                timeBox.addItem(String.format("%02d:%02d", h, m));
            }
        }

        timeBox.setFont(fieldFont);

        // Етикети
        JLabel clientLabel = new JLabel("Име на клиент:");
        JLabel serviceLabel = new JLabel("Услуга:");
        JLabel dateLabel = new JLabel("Дата:");
        JLabel timeLabel = new JLabel("Час:");

        clientLabel.setFont(labelFont);
        serviceLabel.setFont(labelFont);
        dateLabel.setFont(labelFont);
        timeLabel.setFont(labelFont);

        form.add(clientLabel);
        form.add(clientField);

        form.add(serviceLabel);
        form.add(serviceBox);

        form.add(dateLabel);
        form.add(datePanel);

        form.add(timeLabel);
        form.add(timeBox);

        // Основни бутони
        JButton addButton = new JButton("Добави резервация");
        JButton deleteButton = new JButton("Изтрий резервация");

        addButton.setFont(buttonFont);
        deleteButton.setFont(buttonFont);

        addButton.setPreferredSize(new Dimension(350, 50));
        deleteButton.setPreferredSize(new Dimension(350, 50));

        addButton.addActionListener(e -> addReservation());
        deleteButton.addActionListener(e -> deleteReservation());

        form.add(addButton);
        form.add(deleteButton);

        topPanel.add(form, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Таблица
        model = new DefaultTableModel(
                new String[]{"ID", "Клиент", "Услуга", "Дата", "Час"}, 0);

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 15));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 15));

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 35));

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        add(scroll, BorderLayout.CENTER);

        connectToDatabase();
        loadReservations();
    }

    // Зареждане на настройките за базата данни
    void loadDatabaseConfig() {

        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream("db.properties")) {

            properties.load(input);

            url = properties.getProperty("db.url");
            user = properties.getProperty("db.user");
            password = properties.getProperty("db.password");

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Файлът db.properties не е намерен!",
                    "Грешка",
                    JOptionPane.ERROR_MESSAGE
            );

            System.exit(1);
        }
    }

    // Създаване на меню
    void createMenu() {

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        fileMenu.setFont(new Font("Arial", Font.PLAIN, 15));

        JMenuItem refreshItem = new JMenuItem("Обнови резервациите");
        JMenuItem exitItem = new JMenuItem("Изход");

        refreshItem.addActionListener(e -> loadReservations());

        exitItem.addActionListener(e -> {

            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Сигурни ли сте, че искате да излезете?",
                    "Изход",
                    JOptionPane.YES_NO_OPTION
            );

            if (answer == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Помощ");
        helpMenu.setFont(new Font("Arial", Font.PLAIN, 15));

        JMenuItem aboutItem = new JMenuItem("За програмата");

        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "RESERVE - Система за управление на резервации\n\n"
                        + "Автор: Ростислав Станоев\n"
                        + "Факултетен номер: 24180051\n"
                        + "Университет: УНСС\n"
                        + "Специалност: Бизнес информатика и комуникации",
                "За програмата",
                JOptionPane.INFORMATION_MESSAGE
        ));

        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // Връзка с базата данни
    Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    void connectToDatabase() {

        try {
            Connection con = getConnection();
            con.close();

            System.out.println("Връзката е успешна!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Календар
    void openCalendar() {

        final YearMonth[] month = {
                YearMonth.from(selectedDate)
        };

        JDialog dialog = new JDialog(this, "Избери дата", true);

        dialog.setSize(480, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 0));

        JButton previous = new JButton("<");
        JButton next = new JButton(">");

        previous.setFont(new Font("Arial", Font.BOLD, 20));
        next.setFont(new Font("Arial", Font.BOLD, 20));

        previous.setPreferredSize(new Dimension(75, 45));
        next.setPreferredSize(new Dimension(75, 45));

        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 18));

        top.add(previous, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(next, BorderLayout.EAST);

        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel days = new JPanel(new GridLayout(7, 7, 5, 5));

        String[] week = {
                "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд"
        };

        for (String day : week) {

            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 14));

            days.add(label);
        }

        Runnable showMonth = () -> {

            String monthName = month[0].getMonth().getDisplayName(
                    TextStyle.FULL, new Locale("bg", "BG"));

            monthName = monthName.substring(0, 1).toUpperCase()
                    + monthName.substring(1);

            monthLabel.setText(monthName + " " + month[0].getYear());

            while (days.getComponentCount() > 7) {
                days.remove(7);
            }

            int start = month[0].atDay(1).getDayOfWeek().getValue();

            for (int i = 1; i < start; i++) {
                days.add(new JLabel(""));
            }

            for (int d = 1; d <= month[0].lengthOfMonth(); d++) {

                final int day = d;

                JButton button = new JButton(String.valueOf(d));

                button.setFont(new Font("Arial", Font.PLAIN, 15));

                button.addActionListener(e -> {

                    selectedDate = month[0].atDay(day);

                    dateField.setText(selectedDate.format(formatter));

                    dialog.dispose();
                });

                days.add(button);
            }

            while (days.getComponentCount() < 49) {
                days.add(new JLabel(""));
            }

            days.revalidate();
            days.repaint();
        };

        previous.addActionListener(e -> {
            month[0] = month[0].minusMonths(1);
            showMonth.run();
        });

        next.addActionListener(e -> {
            month[0] = month[0].plusMonths(1);
            showMonth.run();
        });

        showMonth.run();

        dialog.add(top, BorderLayout.NORTH);
        dialog.add(days, BorderLayout.CENTER);

        dialog.setVisible(true);
    }

    // Зареждане на резервациите
    void loadReservations() {

        model.setRowCount(0);

        String sql = "SELECT * FROM Reservations ORDER BY ID DESC";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                LocalDate date = rs.getDate("ReservationDate").toLocalDate();

                model.addRow(new Object[]{
                        rs.getInt("ID"),
                        rs.getString("ClientName"),
                        rs.getString("Service"),
                        date.format(formatter),
                        rs.getTime("ReservationTime").toString().substring(0, 5)
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Добавяне на резервация
    void addReservation() {

        String client = clientField.getText().trim();
        String service = (String) serviceBox.getSelectedItem();
        String date = selectedDate.toString();
        String time = (String) timeBox.getSelectedItem();

        if (client.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Въведете име на клиент!");

            return;
        }

        String sql = "INSERT INTO Reservations "
                + "(ClientName, Service, ReservationDate, ReservationTime) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, client);
            ps.setString(2, service);
            ps.setDate(3, Date.valueOf(date));
            ps.setTime(4, Time.valueOf(time + ":00"));

            ps.executeUpdate();

            clientField.setText("");

            loadReservations();

            JOptionPane.showMessageDialog(this,
                    "Резервацията е добавена успешно!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Изтриване на резервация
    void deleteReservation() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Изберете резервация от таблицата!");

            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Да изтриете ли резервацията?",
                "Потвърждение",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) return;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM Reservations WHERE ID = ?")) {

            ps.setInt(1, id);

            ps.executeUpdate();

            loadReservations();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ReservationSystem().setVisible(true);
        });
    }
}