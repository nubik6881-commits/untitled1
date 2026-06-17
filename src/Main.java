import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class Main extends JFrame {
    // === АВТОРИЗАЦИЯ ===
    JTextField loginField = new JTextField(15);
    JPasswordField passField = new JPasswordField(15);
    Map<String,String> users = new HashMap<>();
    String currentUser = "Гость";

    // === ОСНОВНОЕ ===
    JTextField search = new JTextField();
    DefaultTableModel resModel = new DefaultTableModel(new String[]{"ID","Название","Цена","Наличие"},0);
    DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Название","Кол-во","Сумма"},0);
    java.util.List<Part> parts = new ArrayList<>();
    java.util.List<CartItem> cart = new ArrayList<>();
    Map<String,Double> promos = new HashMap<>();
    JLabel totalLbl = new JLabel("Итого: 0 ₽");
    JLabel userLabel = new JLabel("👤 Гость");
    JPanel mainPanel;

    public Main() {
        setTitle("🚗 АвтоЗапчасти");
        setSize(700,500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initData();
        showLogin();
    }

    // === ЭКРАН ВХОДА ===
    void showLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);

        gbc.gridx=0; gbc.gridy=0; panel.add(new JLabel("🚗 АВТОЗАПЧАСТИ"),gbc);
        gbc.gridy=1; panel.add(new JLabel("Логин:"),gbc); gbc.gridx=1; panel.add(loginField,gbc);
        gbc.gridx=0; gbc.gridy=2; panel.add(new JLabel("Пароль:"),gbc); gbc.gridx=1; panel.add(passField,gbc);

        JButton loginBtn = new JButton("Вход");
        loginBtn.addActionListener(e -> login());
        JButton regBtn = new JButton("Регистрация");
        regBtn.addActionListener(e -> register());

        gbc.gridx=0; gbc.gridy=3; panel.add(loginBtn,gbc); gbc.gridx=1; panel.add(regBtn,gbc);
        gbc.gridx=0; gbc.gridy=4; gbc.gridwidth=2;
        JLabel info = new JLabel("Тестовый: admin / 123");
        info.setFont(new Font("Arial", Font.PLAIN, 11));
        info.setForeground(Color.GRAY);
        panel.add(info,gbc);

        getContentPane().removeAll();
        add(panel);
        revalidate();
        repaint();
        setVisible(true);
    }

    void login() {
        String login = loginField.getText();
        String pass = new String(passField.getPassword());
        if (users.containsKey(login) && users.get(login).equals(pass)) {
            currentUser = login;
            JOptionPane.showMessageDialog(this, "✅ Добро пожаловать, " + login + "!");
            showMain();
        } else if (login.equals("admin") && pass.equals("123")) {
            currentUser = "admin";
            JOptionPane.showMessageDialog(this, "✅ Добро пожаловать, admin!");
            showMain();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Неверный логин или пароль");
        }
    }

    void register() {
        String login = loginField.getText().trim();
        String pass = new String(passField.getPassword());
        if (login.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните поля");
            return;
        }
        if (users.containsKey(login)) {
            JOptionPane.showMessageDialog(this, "Пользователь уже существует");
            return;
        }
        users.put(login, pass);
        JOptionPane.showMessageDialog(this, "✅ Регистрация успешна!");
        loginField.setText("");
        passField.setText("");
    }

    // === ГЛАВНОЕ ОКНО ===
    void showMain() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        userLabel.setText("👤 " + currentUser);

        // Шапка
        JPanel header = new JPanel();
        header.setBackground(new Color(33,150,243));
        header.add(new JLabel("🚗 АВТОЗАПЧАСТИ"));
        header.add(new JLabel("| ИСП-24 | Рязанов М."));
        header.add(userLabel);
        JButton logoutBtn = new JButton("🚪");
        logoutBtn.addActionListener(e -> { cart.clear(); currentUser="Гость"; showLogin(); });
        header.add(logoutBtn);
        add(header, BorderLayout.NORTH);

        // Центр
        JPanel center = new JPanel(new GridLayout(1,2,5,5));
        center.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        // Лево - поиск
        JPanel left = new JPanel(new BorderLayout(5,5));
        left.setBorder(BorderFactory.createTitledBorder("🔍 Поиск"));
        JPanel sp = new JPanel(new BorderLayout());
        JButton srchBtn = new JButton("Найти");
        srchBtn.addActionListener(e -> search());
        sp.add(search, BorderLayout.CENTER);
        sp.add(srchBtn, BorderLayout.EAST);
        left.add(sp, BorderLayout.NORTH);
        JTable resTable = new JTable(resModel);
        resTable.setRowHeight(25);
        left.add(new JScrollPane(resTable), BorderLayout.CENTER);
        JButton addBtn = new JButton("➕ В корзину");
        addBtn.addActionListener(e -> addToCart(resTable.getSelectedRow()));
        left.add(addBtn, BorderLayout.SOUTH);
        center.add(left);

        // Право - корзина
        JPanel right = new JPanel(new BorderLayout(5,5));
        right.setBorder(BorderFactory.createTitledBorder("🛒 Корзина"));
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new GridLayout(2,1));
        bottom.add(totalLbl);
        JPanel btns = new JPanel(new GridLayout(1,3,5,5));
        JButton delBtn = new JButton("🗑️");
        delBtn.addActionListener(e -> removeFromCart(cartTable.getSelectedRow()));
        JButton clearBtn = new JButton("🧹");
        clearBtn.addActionListener(e -> clearCart());
        JButton orderBtn = new JButton("💳");
        orderBtn.addActionListener(e -> checkout());
        btns.add(delBtn); btns.add(clearBtn); btns.add(orderBtn);
        bottom.add(btns);
        right.add(bottom, BorderLayout.SOUTH);
        center.add(right);
        add(center, BorderLayout.CENTER);

        // Низ
        JPanel footer = new JPanel();
        footer.setBackground(Color.LIGHT_GRAY);
        footer.add(new JLabel("Промокоды: AUTO10(10%) AUTO20(20%) SKIDKA50(50%)"));
        add(footer, BorderLayout.SOUTH);

        revalidate();
        repaint();
        setVisible(true);
        updateCart();
    }

    // === ВСЕ ОСТАЛЬНЫЕ МЕТОДЫ БЕЗ ИЗМЕНЕНИЙ ===
    void initData() {
        parts.add(new Part(1,"Тормозные колодки","BP-4044","Bosch",2450,15));
        parts.add(new Part(2,"Масляный фильтр","OC-595","MANN",680,42));
        parts.add(new Part(3,"Фильтр воздушный","AF-1200","K&N",3200,8));
        parts.add(new Part(4,"Тормозной диск","TR-700","ATE",5600,5));
        parts.add(new Part(5,"Моторное масло","OL-5W30","Castrol",4200,30));
        parts.add(new Part(6,"Свеча зажигания","SP-883","NGK",350,100));
        parts.add(new Part(7,"Амортизатор","SH-300","Sachs",4500,10));
        parts.add(new Part(8,"Аккумулятор","BA-150","Varta",6500,7));
        parts.add(new Part(9,"Ремень ГРМ","RB-200","Gates",1800,20));
        parts.add(new Part(10,"Сцепление","CL-200","LUK",8500,3));
        promos.put("AUTO10",0.10); promos.put("AUTO20",0.20); promos.put("SKIDKA50",0.50);
        users.put("user", "123");
    }

    void search() {
        String q = search.getText().toLowerCase();
        resModel.setRowCount(0);
        for (Part p : parts) {
            if (p.name.toLowerCase().contains(q) || p.article.toLowerCase().contains(q)) {
                resModel.addRow(new Object[]{p.id,p.name,p.price+" ₽",p.stock+" шт"});
            }
        }
        if (resModel.getRowCount()==0) JOptionPane.showMessageDialog(this,"Ничего не найдено");
    }

    void addToCart(int row) {
        if (row<0) { JOptionPane.showMessageDialog(this,"Выберите товар"); return; }
        int id = (int)resModel.getValueAt(row,0);
        Part p = getPart(id);
        if (p==null) return;
        String s = JOptionPane.showInputDialog("Количество:");
        if (s==null) return;
        try {
            int q = Integer.parseInt(s);
            if (q>p.stock) { JOptionPane.showMessageDialog(this,"Недостаточно! Есть "+p.stock); return; }
            for (CartItem it : cart) {
                if (it.part.id==p.id) {
                    if (p.stock < it.qty+q) { JOptionPane.showMessageDialog(this,"Недостаточно!"); return; }
                    it.qty += q; p.stock -= q; updateCart(); return;
                }
            }
            cart.add(new CartItem(p,q)); p.stock -= q; updateCart();
            JOptionPane.showMessageDialog(this,"✅ Добавлено!");
        } catch(Exception e) { JOptionPane.showMessageDialog(this,"Введите число"); }
    }

    void removeFromCart(int row) {
        if (row<0) { JOptionPane.showMessageDialog(this,"Выберите товар"); return; }
        CartItem it = cart.get(row);
        it.part.stock += it.qty;
        cart.remove(row);
        updateCart();
    }

    void clearCart() {
        if (cart.isEmpty()) return;
        if (JOptionPane.showConfirmDialog(this,"Очистить?")==0) {
            for (CartItem it : cart) it.part.stock += it.qty;
            cart.clear(); updateCart();
        }
    }

    void updateCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (CartItem it : cart) {
            cartModel.addRow(new Object[]{it.part.name,it.qty,it.total()+" ₽"});
            total += it.total();
        }
        totalLbl.setText("Итого: "+total+" ₽");
    }

    void checkout() {
        if (cart.isEmpty()) { JOptionPane.showMessageDialog(this,"Корзина пуста"); return; }
        double total = 0;
        for (CartItem it : cart) total += it.total();
        String code = JOptionPane.showInputDialog("Промокод:");
        double disc = 0;
        if (code!=null && promos.containsKey(code.toUpperCase())) {
            disc = promos.get(code.toUpperCase());
            JOptionPane.showMessageDialog(this,"✅ Скидка "+(disc*100)+"%");
        }
        double price = total*(1-disc);
        String[] deliv = {"Самовывоз","Доставка"};
        int d = JOptionPane.showOptionDialog(this,"Способ получения:","Доставка",0,3,null,deliv,deliv[0]);
        String addr = "";
        if (d==1) {
            addr = JOptionPane.showInputDialog("Адрес:");
            if (addr==null || addr.trim().isEmpty()) return;
        }
        String[] pay = {"Карта","Наличные"};
        int p = JOptionPane.showOptionDialog(this,"Оплата:","Оплата",0,3,null,pay,pay[0]);
        JOptionPane.showMessageDialog(this,"✅ ЗАКАЗ ОФОРМЛЕН!\n№#"+(new Random().nextInt(9000)+1000)+"\nСумма: "+price+" ₽\n"+(d==0?"Самовывоз":"Доставка "+(d==1?addr:"")));
        for (CartItem it : cart) { it.part.stock += it.qty; }
        cart.clear(); updateCart();
    }

    Part getPart(int id) {
        for (Part p : parts) if (p.id==id) return p;
        return null;
    }

    class Part { int id; String name,article,brand; double price; int stock; Part(int id,String n,String a,String b,double p,int s){this.id=id;name=n;article=a;brand=b;price=p;stock=s;} }
    class CartItem { Part part; int qty; CartItem(Part p,int q){part=p;qty=q;} double total(){return part.price*qty;} }

    public static void main(String[] args) { SwingUtilities.invokeLater(()->new Main()); }
}
