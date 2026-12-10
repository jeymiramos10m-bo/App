package gestor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;

public class MainWindow extends JFrame {
    private final Storage.Data data = Storage.load();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final DefaultListModel<Task> taskModel = new DefaultListModel<>();
    private final JList<Task> taskList = new JList<>(taskModel);
    private final DataStructures.DependencyGraph graph = new DataStructures.DependencyGraph();
    private final JLabel pageTitle = new JLabel("Panel general");
    private final JLabel pageSubtitle = new JLabel("Una vista clara de tus actividades.");
    private final Color navy = new Color(42, 45, 105);
    private final Color blue = new Color(116, 86, 220);
    private final Color blueDark = new Color(83, 61, 175);
    private final Color bg = new Color(246, 247, 255);
    private final Color ink = new Color(43, 48, 70);
    private final Color muted = new Color(112, 116, 145);
    private final Color line = new Color(225, 224, 244);
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public MainWindow() {
        setTitle("TaskFlow | Gestor de tareas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(bg);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(bg);
        setContentPane(root);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(bg);
        workspace.add(buildTopbar(), BorderLayout.NORTH);
        content.setBackground(bg);
        content.add(homePanel(), "inicio");
        content.add(tasksPanel(), "tareas");
        content.add(projectsPanel(), "proyectos");
        content.add(textPanel("Tareas prioritarias", "Actividades pendientes organizadas por importancia y fecha.", "cola"), "cola");
        content.add(textPanel("Calendario de entregas", "Consulta tus actividades ordenadas por fecha límite.", "arbol"), "arbol");
        content.add(textPanel("Relaciones entre tareas", "Consulta qué actividades necesitan que otras se completen primero.", "grafo"), "grafo");
        content.add(searchPanel(), "buscar");
        workspace.add(content, BorderLayout.CENTER);
        root.add(workspace, BorderLayout.CENTER);
        refreshTasks();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(navy);
        side.setPreferredSize(new Dimension(235, 0));
        side.setBorder(new EmptyBorder(25, 15, 20, 15));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel mark = new JLabel("✓");
        mark.setOpaque(true); mark.setBackground(new Color(35, 190, 180)); mark.setForeground(Color.BLACK);
        mark.setFont(new Font("SansSerif", Font.BOLD, 22)); mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setPreferredSize(new Dimension(42, 42)); mark.setMaximumSize(new Dimension(42, 42));
        JLabel brand = new JLabel("  TASKFLOW"); brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 18));
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brandRow.setOpaque(false); brandRow.add(mark); brandRow.add(brand);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brandRow);
        JLabel caption = new JLabel("ORGANIZA · PRIORIZA · AVANZA");
        caption.setForeground(new Color(166, 181, 202)); caption.setFont(new Font("SansSerif", Font.PLAIN, 9));
        caption.setBorder(new EmptyBorder(12, 2, 30, 0)); caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(caption);
        addNav(side, "⌂", "Panel general", "inicio");
        addNav(side, "▤", "Tareas", "tareas");
        addNav(side, "▦", "Proyectos", "proyectos");
        JLabel tools = new JLabel("HERRAMIENTAS"); tools.setForeground(new Color(139, 157, 183));
        tools.setFont(new Font("SansSerif", Font.BOLD, 10)); tools.setBorder(new EmptyBorder(27, 12, 10, 0));
        tools.setAlignmentX(Component.LEFT_ALIGNMENT); side.add(tools);
        addNav(side, "★", "Tareas prioritarias", "cola");
        addNav(side, "▦", "Calendario de entregas", "arbol");
        addNav(side, "↔", "Relaciones de tareas", "grafo");
        addNav(side, "⌕", "Explorar tareas", "buscar");
        side.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("GESTOR DE TAREAS  ·  JAVA");
        footer.setForeground(new Color(139, 157, 183)); footer.setFont(new Font("SansSerif", Font.PLAIN, 9));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT); side.add(footer);
        return side;
    }

    private void addNav(JPanel side, String icon, String label, String key) {
        JButton b = new JButton("  " + icon + "     " + label);
        b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setMaximumSize(new Dimension(205, 43));
        b.setPreferredSize(new Dimension(205, 43)); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("SansSerif", Font.BOLD, 12)); b.setForeground(Color.BLACK);
        b.setBackground(new Color(225, 220, 255)); b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(176, 163, 238), 1, true), new EmptyBorder(0, 10, 0, 5)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setOpaque(true);
        Color navNormal = b.getBackground();
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(new Color(190, 239, 234)); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { b.setBackground(navNormal); }
        });
        b.addActionListener(e -> {
            refreshTasks(); cards.show(content, key);
            pageTitle.setText(label);
            pageSubtitle.setText(subtitleFor(key));
        });
        side.add(b); side.add(Box.createVerticalStrut(5));
    }

    private String subtitleFor(String key) {
        return switch (key) {
            case "inicio" -> "Una vista clara de tus actividades.";
            case "tareas" -> "Crea, consulta y actualiza tus actividades.";
            case "proyectos" -> "Agrupa tus tareas en proyectos.";
            case "cola" -> "Identifica qué actividad conviene atender primero.";
            case "arbol" -> "Consulta tus entregas en orden cronológico.";
            case "grafo" -> "Visualiza los requisitos entre tus actividades.";
            default -> "Encuentra tareas y consulta diferentes ordenamientos.";
        };
    }

    private JPanel buildTopbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE); bar.setBorder(new EmptyBorder(18, 30, 18, 30));
        JPanel labels = new JPanel(); labels.setOpaque(false); labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 22)); pageTitle.setForeground(navy);
        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12)); pageSubtitle.setForeground(muted);
        labels.add(pageTitle); labels.add(Box.createVerticalStrut(4)); labels.add(pageSubtitle);
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("es", "MX"))));
        date.setForeground(muted); date.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bar.add(labels, BorderLayout.WEST); bar.add(date, BorderLayout.EAST);
        return bar;
    }

    private JPanel pageBody() {
        JPanel p = new JPanel(new BorderLayout(18, 18)); p.setBackground(bg);
        p.setBorder(new EmptyBorder(25, 30, 28, 30)); return p;
    }

    private JPanel homePanel() {
        JPanel p = pageBody();
        JPanel top = new JPanel(new GridLayout(1, 3, 15, 15)); top.setOpaque(false);
        top.add(statCard("TOTAL DE TAREAS", () -> String.valueOf(data.tasks.size()), "▤", new Color(116, 86, 220)));
        top.add(statCard("PENDIENTES", () -> String.valueOf(data.tasks.stream().filter(t -> !t.isCompleted()).count()), "◷", new Color(244, 165, 66)));
        top.add(statCard("COMPLETADAS", () -> String.valueOf(data.tasks.stream().filter(Task::isCompleted).count()), "✓", new Color(35, 174, 153)));
        JPanel center = new JPanel(new BorderLayout(12, 12)); center.setOpaque(false);
        JLabel section = sectionTitle("Próximas tareas", "Actividades ordenadas por fecha de entrega");
        DefaultListModel<Task> upcomingModel = new DefaultListModel<>();
        data.tasks.stream().filter(t -> !t.isCompleted()).sorted(Comparator.comparing(Task::getDueDate)).limit(6).forEach(upcomingModel::addElement);
        JList<Task> upcoming = new JList<>(upcomingModel); styleTaskList(upcoming);
        JScrollPane scroll = new JScrollPane(upcoming); styleScroll(scroll);
        center.add(section, BorderLayout.NORTH); center.add(scroll, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH); p.add(center, BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String name, java.util.function.Supplier<String> value, String symbol, Color accent) {
        JPanel c = new JPanel(new BorderLayout(12, 8)); c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(accent, 2, true), new EmptyBorder(18, 20, 18, 20)));
        JLabel n = new JLabel(name); n.setForeground(muted); n.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel v = new JLabel(value.get()); v.setForeground(navy); v.setFont(new Font("SansSerif", Font.BOLD, 30));
        JLabel ico = new JLabel(symbol); ico.setOpaque(true); ico.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
        ico.setForeground(accent); ico.setFont(new Font("SansSerif", Font.BOLD, 22)); ico.setHorizontalAlignment(SwingConstants.CENTER);
        ico.setPreferredSize(new Dimension(48, 48));
        c.add(n, BorderLayout.NORTH); c.add(v, BorderLayout.CENTER); c.add(ico, BorderLayout.EAST);
        return c;
    }

    private JPanel tasksPanel() {
        JPanel p = pageBody();
        JPanel heading = new JPanel(new BorderLayout()); heading.setOpaque(false);
        heading.add(sectionTitle("Todas las tareas", "Selecciona una actividad para actualizar su estado."), BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); actions.setOpaque(false);
        JButton add = primaryButton("+ Nueva tarea"); JButton done = secondaryButton("Marcar completada"); JButton del = dangerButton("Eliminar");
        add.addActionListener(e -> addTask());
        done.addActionListener(e -> { Task t = taskList.getSelectedValue(); if (t != null) { t.setCompleted(!t.isCompleted()); save(); refreshTasks(); } else info("Selecciona una tarea primero."); });
        del.addActionListener(e -> { Task t = taskList.getSelectedValue(); if (t != null && confirm("¿Eliminar la tarea seleccionada?")) { data.tasks.remove(t); save(); refreshTasks(); } });
        actions.add(add); actions.add(done); actions.add(del); heading.add(actions, BorderLayout.EAST);
        styleTaskList(taskList); JScrollPane scroll = new JScrollPane(taskList); styleScroll(scroll);
        p.add(heading, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void styleTaskList(JList<Task> list) {
        list.setBackground(Color.WHITE); list.setForeground(ink); list.setSelectionBackground(new Color(225, 237, 253));
        list.setSelectionForeground(navy); list.setFont(new Font("SansSerif", Font.PLAIN, 13));
        list.setFixedCellHeight(48); list.setBorder(new EmptyBorder(5, 10, 5, 10));
        list.setCellRenderer((j, value, index, selected, focus) -> {
            JLabel label = new JLabel("  " + value.getTitle() + "     ·     " + value.getDueDate().format(dateFormat)
                    + "     ·     Prioridad " + value.getPriority() + "     ·     " + (value.isCompleted() ? "Completada" : "Pendiente"));
            label.setOpaque(true); label.setFont(new Font("SansSerif", Font.PLAIN, 12));
            label.setBorder(new EmptyBorder(8, 8, 8, 8));
            label.setBackground(selected ? new Color(225, 237, 253) : Color.WHITE);
            label.setForeground(value.isCompleted() ? muted : ink);
            return label;
        });
    }

    private JPanel projectsPanel() {
        JPanel p = pageBody();
        DefaultListModel<Project> model = new DefaultListModel<>(); JList<Project> list = new JList<>(model);
        Runnable fill = () -> { model.clear(); data.projects.forEach(model::addElement); };
        fill.run(); list.setFont(new Font("SansSerif", Font.PLAIN, 14)); list.setFixedCellHeight(45);
        list.setBorder(new EmptyBorder(8, 12, 8, 12)); list.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(list); styleScroll(scroll);
        JButton add = primaryButton("+ Nuevo proyecto");
        add.addActionListener(e -> {
            JTextField name = new JTextField(); JTextField desc = new JTextField();
            Object[] fields = {"Nombre del proyecto", name, "Descripción", desc};
            if (JOptionPane.showConfirmDialog(this, fields, "Crear proyecto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION && !name.getText().isBlank()) {
                data.projects.add(new Project(data.nextProjectId++, name.getText().trim(), desc.getText().trim())); save(); fill.run();
            }
        });
        JPanel head = new JPanel(new BorderLayout()); head.setOpaque(false);
        head.add(sectionTitle("Tus proyectos", "Mantén las actividades agrupadas por objetivo."), BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); buttons.setOpaque(false); buttons.add(add); head.add(buttons, BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER); return p;
    }

    private JPanel textPanel(String title, String subtitle, String type) {
        JPanel p = pageBody(); JTextArea area = new JTextArea(); area.setEditable(false); area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setForeground(ink); area.setBackground(Color.WHITE); area.setBorder(new EmptyBorder(18, 18, 18, 18)); area.setLineWrap(true); area.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(area); styleScroll(scroll);
        JButton refresh = primaryButton("Actualizar vista");
        refresh.addActionListener(e -> {
            if (type.equals("cola")) {
                var q = DataStructures.priorityQueue(data.tasks); StringBuilder b = new StringBuilder();
                while (!q.isEmpty()) b.append("•  ").append(q.poll()).append('\n');
                area.setText(b.length() == 0 ? "No hay tareas pendientes.\nCrea una tarea para comenzar." : b.toString());
            } else if (type.equals("arbol")) {
                var tree = new DataStructures.DateTree(); data.tasks.forEach(tree::insert); StringBuilder b = new StringBuilder();
                tree.inOrder().forEach(t -> b.append("•  ").append(t).append('\n'));
                area.setText(b.length() == 0 ? "No hay tareas registradas." : b.toString());
            } else area.setText(graph.describe());
            area.setCaretPosition(0);
        });
        JPanel head = new JPanel(new BorderLayout()); head.setOpaque(false); head.add(sectionTitle(title, subtitle), BorderLayout.WEST);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT)); bottom.setOpaque(false); bottom.add(refresh);
        if (type.equals("grafo")) { JButton link = secondaryButton("+ Agregar dependencia"); link.addActionListener(e -> addDependency(area)); bottom.add(link); }
        p.add(head, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER); p.add(bottom, BorderLayout.SOUTH); return p;
    }

    private JPanel searchPanel() {
        JPanel p = pageBody(); JTextField query = new JTextField(); query.setFont(new Font("SansSerif", Font.PLAIN, 13));
        query.setPreferredSize(new Dimension(250, 38));
        JTextArea result = new JTextArea(); result.setEditable(false); result.setFont(new Font("Monospaced", Font.PLAIN, 13));
        result.setBackground(Color.WHITE); result.setBorder(new EmptyBorder(15, 15, 15, 15));
        JButton find = primaryButton("Buscar"); JButton date = secondaryButton("Ordenar por fecha"); JButton priority = secondaryButton("Ordenar por prioridad");
        find.addActionListener(e -> showTasks(result, DataStructures.linearSearch(data.tasks, query.getText())));
        query.addActionListener(e -> find.doClick());
        date.addActionListener(e -> showTasks(result, DataStructures.sortedByDate(data.tasks)));
        priority.addActionListener(e -> showTasks(result, DataStructures.sortedByPriority(data.tasks)));
        JPanel search = new JPanel(new BorderLayout(10, 0)); search.setOpaque(false); search.add(query, BorderLayout.CENTER); search.add(find, BorderLayout.EAST);
        JPanel head = new JPanel(new BorderLayout(0, 12)); head.setOpaque(false);
        head.add(sectionTitle("Buscar tareas", "Escribe parte del título o elige un ordenamiento."), BorderLayout.NORTH); head.add(search, BorderLayout.SOUTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); actions.setOpaque(false); actions.add(date); actions.add(priority);
        JScrollPane scroll = new JScrollPane(result); styleScroll(scroll);
        p.add(head, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER); p.add(actions, BorderLayout.SOUTH); return p;
    }

    private JLabel sectionTitle(String title, String subtitle) {
        JLabel label = new JLabel("<html><div style='font-size:15px;font-weight:700;color:#19273e'>" + title
                + "</div><div style='font-size:11px;color:#707491;margin-top:4px'>" + subtitle + "</div></html>");
        return label;
    }

    private void addTask() {
        JTextField title = new JTextField(); JTextField desc = new JTextField();
        JTextField date = new JTextField(LocalDate.now().plusDays(7).toString());
        JSpinner priority = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JComboBox<Project> project = new JComboBox<>(data.projects.toArray(new Project[0]));
        Object[] fields = {"Título de la tarea", title, "Descripción", desc, "Fecha límite (AAAA-MM-DD)", date,
                "Prioridad (1 = baja, 5 = alta)", priority, "Proyecto", project};
        if (JOptionPane.showConfirmDialog(this, fields, "Nueva tarea", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                if (title.getText().isBlank()) throw new IllegalArgumentException();
                Project selected = (Project) project.getSelectedItem(); int projectId = selected == null ? 0 : selected.getId();
                data.tasks.add(new Task(data.nextTaskId++, title.getText().trim(), desc.getText().trim(),
                        LocalDate.parse(date.getText().trim()), (Integer) priority.getValue(), projectId));
                save(); refreshTasks();
            } catch (Exception ex) { info("Revisa el título y la fecha. Usa el formato AAAA-MM-DD."); }
        }
    }

    private void addDependency(JTextArea area) {
        if (data.tasks.size() < 2) { info("Registra al menos dos tareas para crear una dependencia."); return; }
        String a = JOptionPane.showInputDialog(this, "ID de la tarea que depende:");
        if (a == null) return;
        String b = JOptionPane.showInputDialog(this, "ID de la tarea requisito:");
        if (b == null) return;
        try {
            boolean ok = graph.addDependency(Integer.parseInt(a.trim()), Integer.parseInt(b.trim()));
            area.setText(ok ? graph.describe() : "No se agregó la relación. Verifica los IDs y evita crear ciclos.\n\n" + graph.describe());
        } catch (Exception ex) { info("Los IDs deben ser números válidos."); }
    }

    private void refreshTasks() { taskModel.clear(); data.tasks.forEach(taskModel::addElement); }
    private void save() { try { Storage.save(data); } catch (RuntimeException ex) { info(ex.getMessage()); } }
    private void showTasks(JTextArea area, List<Task> tasks) {
        StringBuilder b = new StringBuilder(); tasks.forEach(t -> b.append("•  ").append(t).append('\n'));
        area.setText(b.length() == 0 ? "No se encontraron tareas." : b.toString()); area.setCaretPosition(0);
    }
    private void styleScroll(JScrollPane scroll) { scroll.setBorder(new LineBorder(line, 1, true)); scroll.getViewport().setBackground(Color.WHITE); }
    private JButton primaryButton(String text) { return makeButton(text, new Color(205, 194, 255), Color.BLACK); }
    private JButton secondaryButton(String text) { return makeButton(text, new Color(190, 239, 234), Color.BLACK); }
    private JButton dangerButton(String text) { return makeButton(text, new Color(255, 213, 220), Color.BLACK); }
    private JButton makeButton(String text, Color back, Color fore) {
        JButton b = new JButton(text); b.setFont(new Font("SansSerif", Font.BOLD, 12)); b.setForeground(Color.BLACK); b.setBackground(back);
        b.setFocusPainted(false); b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(back.darker(), 1, true), new EmptyBorder(10, 14, 10, 14))); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setOpaque(true); b.setContentAreaFilled(true);
        return b;
    }
    private boolean confirm(String message) { return JOptionPane.showConfirmDialog(this, message, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION; }
    private void info(String message) { JOptionPane.showMessageDialog(this, message, "Gestor de tareas", JOptionPane.INFORMATION_MESSAGE); }
}

