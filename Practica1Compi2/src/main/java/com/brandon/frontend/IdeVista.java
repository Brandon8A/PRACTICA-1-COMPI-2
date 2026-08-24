/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.brandon.frontend;

import com.brandon.CodexLatinusLexer;
import com.brandon.CodexLatinusParser;
import com.brandon.backend.AST.ASTBuilder;
import com.brandon.backend.AST.ASTGraphvizVisitor;
import com.brandon.backend.AST.NodoAST;
import com.brandon.backend.ast.ASTVisitor;
import com.brandon.backend.ast.GraphvizService;
import com.brandon.backend.configuracion.ColoreadorCodigo;
import com.brandon.backend.errores.ErrorAnalisis;
import com.brandon.backend.errores.ErrorSintactico;
import com.brandon.backend.errores.ManejadorErrores;
import com.brandon.backend.semantico.AnalisisSemantico;
import com.brandon.backend.simulador.PanelSimulacionLR;
import com.brandon.backend.tabla.Simbolo;
import com.brandon.backend.tabla.SimbolosVisitor;
import com.brandon.backend.traductor.PigLatinVisitor;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

/**
 *
 * @author brandon
 */
public class IdeVista extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(IdeVista.class.getName());

    private DefaultTableModel modeloTablaSimbolos;
    private JTable tablaSimbolos;

    //Componentes para el editor
    private JTextPane editorCodigo;
    private JTextArea areaNumerosLinea;
    private JLabel labelPosicionCursor;

    //Componentes de la consola
    private JTextArea consolaSalida;
    private JTable tablaErrores;
    private DefaultTableModel modeloTablaErrores;
    private PanelSimulacionLR vistaSimulacion;
    private JLabel labelImagenAST;
    private JPanel panelAST;
    private NodoAST astActual;
    private javax.swing.JMenuItem traducirPigLatinItem;

    //Control de archivos
    private File archivoActual = null;

    /**
     * Creates new form IdeVista
     */
    public IdeVista() {
        initComponents();

        panelIde.setLayout(new BorderLayout());

        // Eventos del menu
        eventosMenu();

        configurarTraductorPigLatin();

        // Crear editor de código con líneas
        JPanel panelEditor = crearEditor();

        // Crear pestañas derechas
        JTabbedPane pestanasDerecha = new JTabbedPane();

        // Apartado para el AST
        panelAST = new JPanel(new BorderLayout());
        labelImagenAST = new JLabel("Genera o compila código para visualizar el AST", SwingConstants.CENTER);
        panelAST.add(new JScrollPane(labelImagenAST), BorderLayout.CENTER);
        /*
        JPanel panelAST = new JPanel(new BorderLayout());
        panelAST.add(new JLabel("Aquí se graficará el AST", SwingConstants.CENTER));
         */
        String[] columnasErrores = {"Tipo", "Línea", "Columna", "Mensaje"};
        // Inicializar explícitamente como DefaultTableModel
        modeloTablaErrores = new DefaultTableModel(columnasErrores, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hace que las celdas no sean editables por el usuario
            }
        };
        tablaErrores = new JTable(modeloTablaErrores);

        //Configuración de Tabla de Símbolos 
        String[] columnasSimbolos = {"Identificador", "Tipo", "Categoría", "Ámbito", "Línea"};
        modeloTablaSimbolos = new DefaultTableModel(columnasSimbolos, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaSimbolos = new JTable(modeloTablaSimbolos);

        // Apartado para la tabla de símbolos
        JPanel panelSimbolos = new JPanel(new BorderLayout());
        panelSimbolos.add(new JScrollPane(tablaSimbolos), BorderLayout.CENTER);

        // Apartado para la pila de llamadas
        vistaSimulacion = new PanelSimulacionLR();

        // Pestañas
        pestanasDerecha.addTab("🌳AST", panelAST);
        pestanasDerecha.addTab("📊Tabla Símbolos", panelSimbolos);
        pestanasDerecha.addTab("🥞Pila Procesos", vistaSimulacion);
        pestanasDerecha.addTab("AST", panelAST);

        // Editor izquierda vs pestañas derecha
        JSplitPane splitSuperior = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelEditor, pestanasDerecha);

        splitSuperior.setResizeWeight(0.5);

        // Pestañas inferiores
        JTabbedPane pestanasInferiores = new JTabbedPane();

        consolaSalida = new JTextArea();
        consolaSalida.setEditable(false);
        consolaSalida.setBackground(new Color(30, 30, 30));
        consolaSalida.setForeground(Color.GREEN);
        consolaSalida.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollConsola = new JScrollPane(consolaSalida);

        JScrollPane scrollErrores = new JScrollPane(tablaErrores);

        pestanasInferiores.addTab("🖥Consola", scrollConsola);

        pestanasInferiores.addTab("⚠️Errores", scrollErrores);

        // Parte superior vs parte inferior
        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.VERTICAL_SPLIT, splitSuperior, pestanasInferiores);

        splitPrincipal.setResizeWeight(0.7);

        // TODO SE AGREGA A panelIde
        panelIde.add(splitPrincipal, BorderLayout.CENTER);

        // Barra de estado
        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        labelPosicionCursor = new JLabel("Línea: 1, Columna: 1  ");

        panelEstado.add(labelPosicionCursor);

        panelIde.add(panelEstado, BorderLayout.SOUTH);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelIde = new javax.swing.JPanel();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuArchivo = new javax.swing.JMenu();
        abrirArchivoItem = new javax.swing.JMenuItem();
        guardarArchivoItem = new javax.swing.JMenuItem();
        descargarArchivoItem = new javax.swing.JMenuItem();
        menuAnalizar = new javax.swing.JMenu();
        btnCompilar = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout panelIdeLayout = new javax.swing.GroupLayout(panelIde);
        panelIde.setLayout(panelIdeLayout);
        panelIdeLayout.setHorizontalGroup(
            panelIdeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1148, Short.MAX_VALUE)
        );
        panelIdeLayout.setVerticalGroup(
            panelIdeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 634, Short.MAX_VALUE)
        );

        menuArchivo.setText("Archivo");

        abrirArchivoItem.setText("Abrir Archivo");
        menuArchivo.add(abrirArchivoItem);

        guardarArchivoItem.setText("Guardar Archivo");
        menuArchivo.add(guardarArchivoItem);

        descargarArchivoItem.setText("Descargar Archivo");
        menuArchivo.add(descargarArchivoItem);

        jMenuBar1.add(menuArchivo);

        menuAnalizar.setText("Analizar");

        btnCompilar.setText("Compilar ");
        btnCompilar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompilarActionPerformed(evt);
            }
        });
        menuAnalizar.add(btnCompilar);

        jMenuBar1.add(menuAnalizar);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelIde, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelIde, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCompilarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompilarActionPerformed
        // TODO add your handling code here:
        this.ejecutarAnalisis();
    }//GEN-LAST:event_btnCompilarActionPerformed

    private void eventosMenu() {
        this.abrirArchivoItem.addActionListener(e -> abrirArchivo());
        this.guardarArchivoItem.addActionListener(e -> guardarArchivo());
        this.descargarArchivoItem.addActionListener(e -> descargarArchivo());
    }

    private JPanel crearEditor() {
        JPanel panel = new JPanel(new BorderLayout());
        editorCodigo = new JTextPane(); //Usar JtextPane para poder utilizar colores
        editorCodigo.setFont(new Font("Monospaced", Font.PLAIN, 14));

        //Numeros de linea
        areaNumerosLinea = new JTextArea("1 ");
        areaNumerosLinea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaNumerosLinea.setBackground(new Color(230, 230, 230));
        areaNumerosLinea.setForeground(Color.GRAY);
        areaNumerosLinea.setEditable(false);

        // Listener para actualizar números de línea cuando cambie el texto
        editorCodigo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarNumerosLinea();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarNumerosLinea();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarNumerosLinea();
            }

            private void refrescar() {
                actualizarNumerosLinea();
                SwingUtilities.invokeLater(() -> ColoreadorCodigo.colorear(editorCodigo));
            }
        });

        editorCodigo.addCaretListener(e -> actualizarPosicionCursor());

        JScrollPane scrollEditor = new JScrollPane(editorCodigo);
        scrollEditor.setRowHeaderView(areaNumerosLinea);

        panel.add(scrollEditor, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarNumerosLinea() {
        // Se obtiene el elemento raíz del documento que contiene las líneas (párrafos)
        javax.swing.text.Element root = editorCodigo.getDocument().getDefaultRootElement();
        int totalLineas = root.getElementCount();

        StringBuilder lineasTexto = new StringBuilder();
        for (int i = 1; i <= totalLineas; i++) {
            lineasTexto.append(i).append("\n");
        }
        areaNumerosLinea.setText(lineasTexto.toString());
    }

    private void actualizarPosicionCursor() {
        try {
            int pos = editorCodigo.getCaretPosition();
            javax.swing.text.Element root = editorCodigo.getDocument().getDefaultRootElement();

            // Obtiene el índice de la línea donde está el cursor
            int linea = root.getElementIndex(pos);
            // Obtiene la posición de inicio de esa línea específica
            int inicioLinea = root.getElement(linea).getStartOffset();
            // La columna es la posición actual menos el inicio de la línea
            int columna = pos - inicioLinea;

            // Se suma 1 para que sean índices base 1 (visualmente amigables)
            labelPosicionCursor.setText("Línea: " + (linea + 1) + ", Columna: " + (columna + 1) + "  ");
        } catch (Exception ex) {
            labelPosicionCursor.setText("Línea: 1, Columna: 1  ");
        }
    }

    //Gestion de archivos
    private void abrirArchivo() {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos de código (*.lat, *.pig)", "lat", "pig");
        fileChooser.setFileFilter(filtro);

        int seleccion = fileChooser.showOpenDialog(this);
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            archivoActual = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(archivoActual))) {
                editorCodigo.read(reader, null);
                consolaSalida.append("Archivo abierto: " + archivoActual.getAbsolutePath() + "\n");
                actualizarNumerosLinea();
                actualizarPosicionCursor();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al abrir el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarArchivo() {
        if (archivoActual == null) {
            descargarArchivo(); // Si es un archivo nuevo sin ruta, redirige a guardar/descargar
        } else {
            escribirEnArchivo(archivoActual);
        }
    }

    private void descargarArchivo() {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos CodexLatinus (*.lat, *.pig)", "lat", "pig");
        fileChooser.setFileFilter(filtro);

        int seleccion = fileChooser.showSaveDialog(this);
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File archivoGuardar = fileChooser.getSelectedFile();

            // Garantizar que conserve o añada extensión válida (.lat por defecto)
            String nombre = archivoGuardar.getName();
            if (!nombre.endsWith(".lat") && !nombre.endsWith(".pig")) {
                archivoGuardar = new File(archivoGuardar.getAbsolutePath() + ".lat");
            }

            archivoActual = archivoGuardar;
            escribirEnArchivo(archivoActual);
        }
    }

    private void escribirEnArchivo(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            editorCodigo.write(writer);
            consolaSalida.append("> Archivo guardado correctamente en: " + file.getAbsolutePath() + "\n");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /*
    private void graficarAST(CodexLatinusParser.ProgramaContext tree) {
        try {
            // 1. Generar la representación DOT mediante Visitor
            ASTVisitor visitor = new ASTVisitor();
            String dotContent = visitor.getDotString(tree);

            // 2. Crear la imagen PNG usando Graphviz
            File imagenPng = GraphvizService.generarImagenAST(dotContent);

            // 3. Cargar la imagen en el JLabel
            ImageIcon icon = new ImageIcon(imagenPng.getAbsolutePath());
            labelImagenAST.setIcon(icon);
            labelImagenAST.setText(""); // Limpiar texto previo

            panelAST.revalidate();
            panelAST.repaint();

        } catch (Exception ex) {
            labelImagenAST.setIcon(null);
            labelImagenAST.setText("<html><body style='color:red;'>Error al generar AST:<br>" + ex.getMessage() + "<br>Asegúrate de tener Graphviz (dot) instalado en el sistema.</body></html>");
        }
    }
     */
    private void graficarAST(NodoAST ast) {

        try {

            if (ast == null) {
                throw new IllegalStateException(
                        "No existe un AST para visualizar."
                );
            }

            // Generar DOT desde nuestro AST
            ASTGraphvizVisitor graphviz = new ASTGraphvizVisitor();

            String dotContent = graphviz.generar(ast);

            // Generar PNG utilizando el servicio existente
            File imagenPng = GraphvizService.generarImagenAST(
                    dotContent
            );

            ImageIcon icon = new ImageIcon(
                    imagenPng.getAbsolutePath()
            );

            labelImagenAST.setIcon(icon);
            labelImagenAST.setText("");

            panelAST.revalidate();
            panelAST.repaint();

        } catch (Exception ex) {

            labelImagenAST.setIcon(null);

            labelImagenAST.setText(
                    "<html><body style='color:red;'>"
                    + "Error al generar AST:<br>"
                    + ex.getMessage()
                    + "<br>Asegúrate de tener Graphviz "
                    + "(dot) instalado en el sistema."
                    + "</body></html>"
            );
        }
    }

    private void ejecutarAnalisis() {

        // Limpiar consola
        consolaSalida.setText("");

        // Limpiar tabla de errores
        modeloTablaErrores.setRowCount(0);

        // Limpiar tabla de símbolos
        modeloTablaSimbolos.setRowCount(0);

        // Obtener código del editor
        String codigo = editorCodigo.getText();

        if (codigo.trim().isEmpty()) {
            consolaSalida.append("> No hay código para analizar.\n");
            return;
        }

        // MANEJADORES DE ERRORES
        ManejadorErrores erroresLexicos = new ManejadorErrores("Lexico");
        ManejadorErrores erroresSintacticos = new ManejadorErrores("Sintactico");

        try {

            // CONFIGURAR LEXER
            CodexLatinusLexer lexer = new CodexLatinusLexer(CharStreams.fromString(codigo));

            // Quitar listener por defecto de ANTLR
            lexer.removeErrorListeners();

            //Propio manejador de errores léxicos
            lexer.addErrorListener(erroresLexicos);

            // CONFIGURAR TOKEN STREAM
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            // CONFIGURAR PARSER
            CodexLatinusParser parser = new CodexLatinusParser(tokens);

            // Quitar listener por defecto
            parser.removeErrorListeners();

            parser.addErrorListener(erroresSintacticos);

            // EJECUTAR PARSER
            CodexLatinusParser.ProgramaContext tree = parser.programa();

            // RECOLECTAR TODOS LOS ERRORES
            List<ErrorAnalisis> todosLosErrores = new ArrayList<>();

            for (ErrorSintactico err : erroresLexicos.getListaErrores()) {

                todosLosErrores.add(
                        new ErrorAnalisis(
                                err.getTipo(),
                                err.getLinea(),
                                err.getColumna(),
                                err.getMotivo()
                        )
                );
            }

            for (ErrorSintactico err : erroresSintacticos.getListaErrores()) {

                todosLosErrores.add(
                        new ErrorAnalisis(
                                err.getTipo(),
                                err.getLinea(),
                                err.getColumna(),
                                err.getMotivo()
                        )
                );
            }

            // MOSTRAR ERRORES LÉXICOS Y SINTÁCTICOS
            for (ErrorAnalisis err : todosLosErrores) {
                modeloTablaErrores.addRow(err.Fila());
            }

            if (todosLosErrores.isEmpty()) {

                // Análisis semántico
                AnalisisSemantico semantico = new AnalisisSemantico();
                semantico.visit(tree);

                // Agregar errores semánticos
                for (AnalisisSemantico.ErrorSemantico err : semantico.getErrores()) {

                    ErrorAnalisis error = new ErrorAnalisis(
                            "Semántico",
                            err.getLinea(),
                            err.getColumna(),
                            err.getMensaje()
                    );
                    todosLosErrores.add(error);
                    modeloTablaErrores.addRow(error.Fila());
                }

                if (semantico.getErrores().isEmpty()) {
                    consolaSalida.append("> Análisis semántico finalizado sin errores.\n");

                    // Tabla de símbolos
                    SimbolosVisitor visitor = new SimbolosVisitor();

                    visitor.visit(tree);

                    for (Simbolo sim : visitor.getTablaSimbolos()) {
                        modeloTablaSimbolos.addRow(sim.Fila());
                    }

                    consolaSalida.append("> Tabla de símbolos generada correctamente.\n");

                    // AST
                    // graficarAST(tree);
                    //consolaSalida.append("> AST generado correctamente.\n");
                    ASTBuilder astBuilder = new ASTBuilder();

                    astActual = astBuilder.construir(tree);

                    if (astActual == null) {
                        consolaSalida.append("> No fue posible construir el AST.\n");

                    } else {
                        graficarAST(astActual);
                        consolaSalida.append("> AST generado correctamente.\n");
                    }

                    // Simulación LR
                    if (vistaSimulacion != null) {
                        vistaSimulacion.cargarSimulacion(codigo);
                        consolaSalida.append("> Pila de procesos lista para ejecutarse.\n");
                    }
                } else {
                    consolaSalida.append("> Se encontraron " + semantico.getErrores().size() + " error(es) semántico(s).\n");
                    consolaSalida.append("> Revisa la pestaña de Errores.\n");
                }
            } else {
                consolaSalida.append("> Se encontraron " + todosLosErrores.size() + " error(es) léxicos/sintácticos.\n");
                consolaSalida.append("> Revisa la pestaña de Errores.\n");
            }
        } catch (Exception ex) {

            consolaSalida.append("> Error durante el análisis: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    private void configurarTraductorPigLatin() {

        traducirPigLatinItem
                = new javax.swing.JMenuItem("Traducir a PigLatin");

        traducirPigLatinItem.addActionListener(
                e -> traducirAPigLatin()
        );

        menuAnalizar.addSeparator();
        menuAnalizar.add(traducirPigLatinItem);
    }

    private void traducirAPigLatin() {

        try {

            if (astActual == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Primero debes compilar el programa "
                        + "para generar el AST.",
                        "AST no disponible",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            PigLatinVisitor traductor = new PigLatinVisitor();

            String codigoPigLatin
                    = traductor.traducir(astActual);

            if (codigoPigLatin == null
                    || codigoPigLatin.trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "La traducción no produjo contenido.",
                        "Traducción",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Mostrar resultado en el editor
            editorCodigo.setText(codigoPigLatin);

            consolaSalida.append(
                    "> Traducción a PigLatin realizada correctamente.\n"
            );

            // Descargar directamente como .pig
            descargarPigLatin(codigoPigLatin);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error durante la traducción:\n"
                    + ex.getMessage(),
                    "Error de traducción",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void descargarPigLatin(String codigoPigLatin) {

        JFileChooser fileChooser
                = new JFileChooser();

        FileNameExtensionFilter filtro
                = new FileNameExtensionFilter(
                        "Código PigLatin (*.pig)",
                        "pig"
                );

        fileChooser.setFileFilter(filtro);

        int seleccion
                = fileChooser.showSaveDialog(this);

        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo
                = fileChooser.getSelectedFile();

        String nombre
                = archivo.getName();

        if (!nombre.toLowerCase().endsWith(".pig")) {

            archivo = new File(
                    archivo.getAbsolutePath() + ".pig"
            );
        }

        try (
                BufferedWriter writer
                = new BufferedWriter(
                        new FileWriter(archivo)
                )) {

            writer.write(codigoPigLatin);

            consolaSalida.append(
                    "> Archivo PigLatin guardado correctamente en: "
                    + archivo.getAbsolutePath()
                    + "\n"
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Archivo PigLatin generado correctamente.",
                    "Traducción completada",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar el archivo PigLatin:\n"
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuItem abrirArchivoItem;
    private javax.swing.JMenuItem btnCompilar;
    private javax.swing.JMenuItem descargarArchivoItem;
    private javax.swing.JMenuItem guardarArchivoItem;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenu menuAnalizar;
    private javax.swing.JMenu menuArchivo;
    private javax.swing.JPanel panelIde;
    // End of variables declaration//GEN-END:variables
}
