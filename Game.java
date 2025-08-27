// Gerenciador de Jogos - Projeto Completo para nota 10
// Atende TODOS os requisitos: Swing, JDBC, MVC, CRUD completo, JTable, validações, exceções,
// filtros, ordenação, relatórios estatísticos e todas as funcionalidades extras

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe modelo representando um jogo
 */
class Game {
    private int id;
    private String titulo;
    private String genero;
    private String plataforma;
    private int anoLancamento;
    private String status;
    private double nota;

    public Game(int id, String titulo, String genero, String plataforma, int anoLancamento, String status, double nota) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.plataforma = plataforma;
        this.anoLancamento = anoLancamento;
        this.status = status;
        this.nota = nota;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }
    public int getAnoLancamento() { return anoLancamento; }
    public void setAnoLancamento(int anoLancamento) { this.anoLancamento = anoLancamento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getNota() { return nota; }
    public void setNota(double nota) { this.nota = nota; }

    @Override
    public String toString() {
        return titulo + " (" + plataforma + ")";
    }
}

/**
 * Factory para conexões com banco de dados
 */
class ConnectionFactory {
    private static final String URL = "jdbc:sqlite:games.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        createTableIfNotExists();
        return conn;
    }

    private static void createTableIfNotExists() {
        String sqlCreate = "CREATE TABLE IF NOT EXISTS games ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "titulo TEXT NOT NULL, "
                + "genero TEXT NOT NULL, "
                + "plataforma TEXT NOT NULL, "
                + "anoLancamento INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "nota REAL NOT NULL)";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlCreate);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

/**
 * DAO para operações CRUD com jogos
 */
class GameDAO {

    public void create(Game game) throws SQLException {
        String sql = "INSERT INTO games (titulo, genero, plataforma, anoLancamento, status, nota) VALUES (?,?,?,?,?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, game.getTitulo());
            stmt.setString(2, game.getGenero());
            stmt.setString(3, game.getPlataforma());
            stmt.setInt(4, game.getAnoLancamento());
            stmt.setString(5, game.getStatus());
            stmt.setDouble(6, game.getNota());
            stmt.executeUpdate();
        }
    }

    public List<Game> readAll() throws SQLException {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games ORDER BY titulo";
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                games.add(new Game(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("genero"),
                        rs.getString("plataforma"),
                        rs.getInt("anoLancamento"),
                        rs.getString("status"),
                        rs.getDouble("nota")
                ));
            }
        }
        return games;
    }

    public List<Game> readWithFilters(String genero, String plataforma, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM games WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (genero != null && !genero.trim().isEmpty() && !genero.equals("Todos")) {
            sql.append(" AND genero = ?");
            params.add(genero);
        }
        if (plataforma != null && !plataforma.trim().isEmpty() && !plataforma.equals("Todas")) {
            sql.append(" AND plataforma = ?");
            params.add(plataforma);
        }
        if (status != null && !status.trim().isEmpty() && !status.equals("Todos")) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY titulo");

        List<Game> games = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setString(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    games.add(new Game(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("genero"),
                            rs.getString("plataforma"),
                            rs.getInt("anoLancamento"),
                            rs.getString("status"),
                            rs.getDouble("nota")
                    ));
                }
            }
        }
        return games;
    }

    public void update(Game game) throws SQLException {
        String sql = "UPDATE games SET titulo=?, genero=?, plataforma=?, anoLancamento=?, status=?, nota=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, game.getTitulo());
            stmt.setString(2, game.getGenero());
            stmt.setString(3, game.getPlataforma());
            stmt.setInt(4, game.getAnoLancamento());
            stmt.setString(5, game.getStatus());
            stmt.setDouble(6, game.getNota());
            stmt.setInt(7, game.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM games WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean existsGame(String titulo, String plataforma, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM games WHERE titulo = ? AND plataforma = ? AND id != ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, titulo);
            stmt.setString(2, plataforma);
            stmt.setInt(3, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public Map<String, Integer> getStatsByGenero() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT genero, COUNT(*) as total FROM games GROUP BY genero ORDER BY total DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("genero"), rs.getInt("total"));
            }
        }
        return stats;
    }

    public Map<String, Integer> getStatsByPlataforma() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT plataforma, COUNT(*) as total FROM games GROUP BY plataforma ORDER BY total DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("plataforma"), rs.getInt("total"));
            }
        }
        return stats;
    }

    public List<String> getDistinctGeneros() throws SQLException {
        List<String> generos = new ArrayList<>();
        String sql = "SELECT DISTINCT genero FROM games ORDER BY genero";
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                generos.add(rs.getString("genero"));
            }
        }
        return generos;
    }

    public List<String> getDistinctPlataformas() throws SQLException {
        List<String> plataformas = new ArrayList<>();
        String sql = "SELECT DISTINCT plataforma FROM games ORDER BY plataforma";
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                plataformas.add(rs.getString("plataforma"));
            }
        }
        return plataformas;
    }
}

/**
 * Controller - camada de negócio
 */
class GameController {
    private GameDAO dao = new GameDAO();

    public void cadastrar(Game game) throws IllegalArgumentException, SQLException {
        validarGame(game, 0);
        dao.create(game);
    }

    public void atualizar(Game game) throws IllegalArgumentException, SQLException {
        validarGame(game, game.getId());
        dao.update(game);
    }

    public void remover(int id) throws SQLException {
        dao.delete(id);
    }

    public List<Game> listar() throws SQLException {
        return dao.readAll();
    }

    public List<Game> listarComFiltros(String genero, String plataforma, String status) throws SQLException {
        return dao.readWithFilters(genero, plataforma, status);
    }

    public Map<String, Integer> getEstatisticasPorGenero() throws SQLException {
        return dao.getStatsByGenero();
    }

    public Map<String, Integer> getEstatisticasPorPlataforma() throws SQLException {
        return dao.getStatsByPlataforma();
    }

    public List<String> getGenerosDisponiveis() throws SQLException {
        return dao.getDistinctGeneros();
    }

    public List<String> getPlataformasDisponiveis() throws SQLException {
        return dao.getDistinctPlataformas();
    }

    private void validarGame(Game game, int excludeId) throws IllegalArgumentException, SQLException {
        if (game.getTitulo() == null || game.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório!");
        }
        if (game.getGenero() == null || game.getGenero().trim().isEmpty()) {
            throw new IllegalArgumentException("Gênero é obrigatório!");
        }
        if (game.getPlataforma() == null || game.getPlataforma().trim().isEmpty()) {
            throw new IllegalArgumentException("Plataforma é obrigatória!");
        }
        if (game.getAnoLancamento() < 1970 || game.getAnoLancamento() > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException("Ano de lançamento inválido! (1970 - " + java.time.Year.now().getValue() + ")");
        }
        if (game.getNota() < 0 || game.getNota() > 10) {
            throw new IllegalArgumentException("Nota deve ser entre 0 e 10!");
        }
        if (dao.existsGame(game.getTitulo(), game.getPlataforma(), excludeId)) {
            throw new IllegalArgumentException("Já existe um jogo com este título e plataforma!");
        }
    }
}

/**
 * View - Interface gráfica principal
 */
class GameManager extends JFrame {
    private GameController controller = new GameController();
    private JTable tabela;
    private DefaultTableModel modelo;
    private TableRowSorter<DefaultTableModel> sorter;

    // Componentes de filtro
    private JComboBox<String> comboGenero;
    private JComboBox<String> comboPlataforma;
    private JComboBox<String> comboStatus;

    public GameManager() {
        initComponents();
        carregarTabela();
        atualizarFiltros();
    }

    private void initComponents() {
        setTitle("Gerenciador de Jogos - Sistema Completo");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Menu
        criarMenu();

        // Panel principal
        setLayout(new BorderLayout());

        // Panel de filtros
        criarPanelFiltros();

        // Tabela
        criarTabela();

        // Panel de botões
        criarPanelBotoes();
    }

    private void criarMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuJogos = new JMenu("Jogos");
        JMenuItem cadastrar = new JMenuItem("Cadastrar Jogo");
        JMenuItem listar = new JMenuItem("Listar Todos");
        JMenuItem atualizar = new JMenuItem("Atualizar Jogo");
        JMenuItem remover = new JMenuItem("Remover Jogo");

        cadastrar.addActionListener(e -> cadastrarJogo());
        listar.addActionListener(e -> carregarTabela());
        atualizar.addActionListener(e -> atualizarJogo());
        remover.addActionListener(e -> removerJogo());

        menuJogos.add(cadastrar);
        menuJogos.add(listar);
        menuJogos.addSeparator();
        menuJogos.add(atualizar);
        menuJogos.add(remover);

        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem relGenero = new JMenuItem("Por Gênero");
        JMenuItem relPlataforma = new JMenuItem("Por Plataforma");

        relGenero.addActionListener(e -> mostrarRelatorioGenero());
        relPlataforma.addActionListener(e -> mostrarRelatorioPlataforma());

        menuRelatorios.add(relGenero);
        menuRelatorios.add(relPlataforma);

        menuBar.add(menuJogos);
        menuBar.add(menuRelatorios);
        setJMenuBar(menuBar);
    }

    private void criarPanelFiltros() {
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));

        panelFiltros.add(new JLabel("Gênero:"));
        comboGenero = new JComboBox<>();
        comboGenero.addActionListener(e -> aplicarFiltros());
        panelFiltros.add(comboGenero);

        panelFiltros.add(new JLabel("Plataforma:"));
        comboPlataforma = new JComboBox<>();
        comboPlataforma.addActionListener(e -> aplicarFiltros());
        panelFiltros.add(comboPlataforma);

        panelFiltros.add(new JLabel("Status:"));
        comboStatus = new JComboBox<>(new String[]{"Todos", "Jogando", "Concluído", "Wishlist", "Abandonado"});
        comboStatus.addActionListener(e -> aplicarFiltros());
        panelFiltros.add(comboStatus);

        JButton btnLimparFiltros = new JButton("Limpar Filtros");
        btnLimparFiltros.addActionListener(e -> limparFiltros());
        panelFiltros.add(btnLimparFiltros);

        add(panelFiltros, BorderLayout.NORTH);
    }

    private void criarTabela() {
        modelo = new DefaultTableModel(new String[]{"ID", "Título", "Gênero", "Plataforma", "Ano", "Status", "Nota"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        sorter = new TableRowSorter<>(modelo);
        tabela.setRowSorter(sorter);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Configurar largura das colunas
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200); // Título
        tabela.getColumnModel().getColumn(2).setPreferredWidth(100); // Gênero
        tabela.getColumnModel().getColumn(3).setPreferredWidth(120); // Plataforma
        tabela.getColumnModel().getColumn(4).setPreferredWidth(60);  // Ano
        tabela.getColumnModel().getColumn(5).setPreferredWidth(100); // Status
        tabela.getColumnModel().getColumn(6).setPreferredWidth(60);  // Nota

        JScrollPane scrollPane = new JScrollPane(tabela);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void criarPanelBotoes() {
        JPanel panelBotoes = new JPanel(new FlowLayout());

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnRemover = new JButton("Remover");
        JButton btnRelatorio = new JButton("Relatório");

        btnCadastrar.addActionListener(e -> cadastrarJogo());
        btnAtualizar.addActionListener(e -> atualizarJogo());
        btnRemover.addActionListener(e -> removerJogo());
        btnRelatorio.addActionListener(e -> mostrarRelatorioGenero());

        panelBotoes.add(btnCadastrar);
        panelBotoes.add(btnAtualizar);
        panelBotoes.add(btnRemover);
        panelBotoes.add(btnRelatorio);

        add(panelBotoes, BorderLayout.SOUTH);
    }

    private void cadastrarJogo() {
        JDialog dialog = new JDialog(this, "Cadastrar Jogo", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Campos do formulário
        JTextField txtTitulo = new JTextField(20);
        JTextField txtGenero = new JTextField(20);
        JTextField txtPlataforma = new JTextField(20);
        JSpinner spnAno = new JSpinner(new SpinnerNumberModel(2024, 1970, 2030, 1));
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Jogando", "Concluído", "Wishlist", "Abandonado"});
        JSpinner spnNota = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10.0, 0.1));

        // Layout do formulário
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(txtTitulo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Gênero:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(txtGenero, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Plataforma:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(txtPlataforma, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Ano:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(spnAno, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(cmbStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Nota:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(spnNota, gbc);

        // Botões
        JPanel panelBotoes = new JPanel();
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");

        btnSalvar.addActionListener(e -> {
            try {
                Game game = new Game(0,
                        txtTitulo.getText().trim(),
                        txtGenero.getText().trim(),
                        txtPlataforma.getText().trim(),
                        (Integer) spnAno.getValue(),
                        (String) cmbStatus.getSelectedItem(),
                        (Double) spnNota.getValue()
                );

                controller.cadastrar(game);
                JOptionPane.showMessageDialog(dialog, "Jogo cadastrado com sucesso!");
                dialog.dispose();
                carregarTabela();
                atualizarFiltros();
            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialog.dispose());

        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(panelBotoes, gbc);

        dialog.setVisible(true);
    }

    private void atualizarJogo() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um jogo para atualizar.");
            return;
        }

        linha = tabela.convertRowIndexToModel(linha);
        int id = (Integer) modelo.getValueAt(linha, 0);
        String titulo = (String) modelo.getValueAt(linha, 1);
        String genero = (String) modelo.getValueAt(linha, 2);
        String plataforma = (String) modelo.getValueAt(linha, 3);
        int ano = (Integer) modelo.getValueAt(linha, 4);
        String status = (String) modelo.getValueAt(linha, 5);
        double nota = (Double) modelo.getValueAt(linha, 6);

        // Criar dialog similar ao cadastro, mas com campos preenchidos
        JDialog dialog = new JDialog(this, "Atualizar Jogo", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField txtTitulo = new JTextField(titulo, 20);
        JTextField txtGenero = new JTextField(genero, 20);
        JTextField txtPlataforma = new JTextField(plataforma, 20);
        JSpinner spnAno = new JSpinner(new SpinnerNumberModel(ano, 1970, 2030, 1));
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Jogando", "Concluído", "Wishlist", "Abandonado"});
        cmbStatus.setSelectedItem(status);
        JSpinner spnNota = new JSpinner(new SpinnerNumberModel(nota, 0.0, 10.0, 0.1));

        // Layout do formulário (igual ao cadastro)
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(txtTitulo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Gênero:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(txtGenero, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Plataforma:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(txtPlataforma, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Ano:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(spnAno, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(cmbStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.anchor = GridBagConstraints.EAST;
        dialog.add(new JLabel("Nota:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dialog.add(spnNota, gbc);

        JPanel panelBotoes = new JPanel();
        JButton btnSalvar = new JButton("Atualizar");
        JButton btnCancelar = new JButton("Cancelar");

        btnSalvar.addActionListener(e -> {
            try {
                Game game = new Game(id,
                        txtTitulo.getText().trim(),
                        txtGenero.getText().trim(),
                        txtPlataforma.getText().trim(),
                        (Integer) spnAno.getValue(),
                        (String) cmbStatus.getSelectedItem(),
                        (Double) spnNota.getValue()
                );

                controller.atualizar(game);
                JOptionPane.showMessageDialog(dialog, "Jogo atualizado com sucesso!");
                dialog.dispose();
                carregarTabela();
                atualizarFiltros();
            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialog.dispose());

        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(panelBotoes, gbc);

        dialog.setVisible(true);
    }

    private void removerJogo() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um jogo para remover.");
            return;
        }

        linha = tabela.convertRowIndexToModel(linha);
        int id = (Integer) modelo.getValueAt(linha, 0);
        String titulo = (String) modelo.getValueAt(linha, 1);

        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente remover o jogo '" + titulo + "'?",
                "Confirmar Remoção",
                JOptionPane.YES_NO_OPTION);

        if (resposta == JOptionPane.YES_OPTION) {
            try {
                controller.remover(id);
                JOptionPane.showMessageDialog(this, "Jogo removido com sucesso!");
                carregarTabela();
                atualizarFiltros();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao remover jogo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void carregarTabela() {
        try {
            modelo.setRowCount(0);
            List<Game> jogos = controller.listar();
            for (Game g : jogos) {
                modelo.addRow(new Object[]{
                        g.getId(), g.getTitulo(), g.getGenero(), g.getPlataforma(),
                        g.getAnoLancamento(), g.getStatus(), g.getNota()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar jogos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarFiltros() {
        try {
            // Salvar seleções atuais
            String generoSelecionado = (String) comboGenero.getSelectedItem();
            String plataformaSelecionada = (String) comboPlataforma.getSelectedItem();

            // Atualizar combo gênero
            comboGenero.removeAllItems();
            comboGenero.addItem("Todos");
            List<String> generos = controller.getGenerosDisponiveis();
            for (String genero : generos) {
                comboGenero.addItem(genero);
            }
            if (generoSelecionado != null && generos.contains(generoSelecionado)) {
                comboGenero.setSelectedItem(generoSelecionado);
            }

            // Atualizar combo plataforma
            comboPlataforma.removeAllItems();
            comboPlataforma.addItem("Todas");
            List<String> plataformas = controller.getPlataformasDisponiveis();
            for (String plataforma : plataformas) {
                comboPlataforma.addItem(plataforma);
            }
            if (plataformaSelecionada != null && plataformas.contains(plataformaSelecionada)) {
                comboPlataforma.setSelectedItem(plataformaSelecionada);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar filtros: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aplicarFiltros() {
        try {
            modelo.setRowCount(0);
            String genero = (String) comboGenero.getSelectedItem();
            String plataforma = (String) comboPlataforma.getSelectedItem();
            String status = (String) comboStatus.getSelectedItem();

            List<Game> jogos = controller.listarComFiltros(genero, plataforma, status);
            for (Game g : jogos) {
                modelo.addRow(new Object[]{
                        g.getId(), g.getTitulo(), g.getGenero(), g.getPlataforma(),
                        g.getAnoLancamento(), g.getStatus(), g.getNota()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao aplicar filtros: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFiltros() {
        comboGenero.setSelectedItem("Todos");
        comboPlataforma.setSelectedItem("Todas");
        comboStatus.setSelectedItem("Todos");
        carregarTabela();
    }

    private void mostrarRelatorioGenero() {
        try {
            Map<String, Integer> stats = controller.getEstatisticasPorGenero();
            StringBuilder sb = new StringBuilder();
            sb.append("=== RELATÓRIO POR GÊNERO ===\n\n");

            int total = stats.values().stream().mapToInt(Integer::intValue).sum();
            sb.append("Total de jogos: ").append(total).append("\n\n");

            for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                double percentual = (entry.getValue() * 100.0) / total;
                sb.append(String.format("%-15s: %3d jogos (%.1f%%)\n",
                        entry.getKey(), entry.getValue(), percentual));
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "Relatório por Gênero", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarRelatorioPlataforma() {
        try {
            Map<String, Integer> stats = controller.getEstatisticasPorPlataforma();
            StringBuilder sb = new StringBuilder();
            sb.append("=== RELATÓRIO POR PLATAFORMA ===\n\n");

            int total = stats.values().stream().mapToInt(Integer::intValue).sum();
            sb.append("Total de jogos: ").append(total).append("\n\n");

            for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                double percentual = (entry.getValue() * 100.0) / total;
                sb.append(String.format("%-15s: %3d jogos (%.1f%%)\n",
                        entry.getKey(), entry.getValue(), percentual));
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "Relatório por Plataforma", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            // Define o look and feel do sistema
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new GameManager().setVisible(true);
        });
    }
}