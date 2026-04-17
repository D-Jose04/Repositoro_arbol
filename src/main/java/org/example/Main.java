package org.example;

import com.mxgraph.layout.mxCompactTreeLayout;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.io.StringReader;

public class Main {
    public static void main(String[] args) {

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}


        SwingUtilities.invokeLater(() -> crearInterfaz());
    }

    private static void crearInterfaz() {
        JFrame frame = new JFrame("Analizador JSON - Proyecto Compiladores");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null); // Centrar en pantalla

        // --- PANEL IZQUIERDO: ÁREA DE TEXTO ---
        JPanel panelIzquierdo = new JPanel(new BorderLayout());

        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        // JSON por defecto al abrir
        textArea.setText("{\n  \"squadName\": \"equipo Animal\",\n  \"Lugar\": \"Safari \",\n  \"formado\": 2016,\n  \"active\": true\n}");

        JScrollPane scrollPane = new JScrollPane(textArea);
        panelIzquierdo.add(new JLabel(" 📝 Ingresa tu código JSON aquí:"), BorderLayout.NORTH);
        panelIzquierdo.add(scrollPane, BorderLayout.CENTER);

        // Botón
        JButton btnGenerar = new JButton("🚀 Generar Árbol Sintáctico");
        btnGenerar.setFont(new Font("Arial", Font.BOLD, 14));
        btnGenerar.setBackground(new Color(33, 150, 243)); // Azul
        btnGenerar.setForeground(Color.WHITE);
        panelIzquierdo.add(btnGenerar, BorderLayout.SOUTH);

        // --- PANEL DERECHO: EL ÁRBOL ---
        mxGraph graph = new mxGraph();
        mxGraphComponent graphComponent = new mxGraphComponent(graph);
        graphComponent.setConnectable(false);
        graphComponent.setToolTips(true);

        // hacer zoom con la rueda del ratón
        graphComponent.addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0) graphComponent.zoomIn();
            else graphComponent.zoomOut();
        });

        // --- PANTALLA DIVIDIDA ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, graphComponent);
        splitPane.setDividerLocation(350); // Qué tan ancho es el área de texto
        frame.add(splitPane);

        // --- ACCIÓN DEL BOTÓN ---
        btnGenerar.addActionListener(e -> {
            String jsonInput = textArea.getText();
            if (jsonInput.trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "El campo está vacío. Ingresa un JSON.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // Limpia el dibujo anterior
                graph.getModel().beginUpdate();
                try {
                    graph.removeCells(graph.getChildVertices(graph.getDefaultParent()));
                } finally {
                    graph.getModel().endUpdate();
                }

                // Analiza el texto nuevo
                Lexer lexer = new Lexer(new StringReader(jsonInput));
                Parser parser = new Parser(lexer);
                parser.parse();
                Nodo raiz = parser.raiz;

                if (raiz != null) {
                    // Dibuja el nuevo árbol
                    graph.getModel().beginUpdate();
                    try {
                        Object parent = graph.getDefaultParent();
                        String estiloRaiz = "fillColor=#FFCDD2;strokeColor=#D32F2F;fontColor=#000000;rounded=1;shadow=1;";
                        Object rootVertex = graph.insertVertex(parent, null, raiz.etiqueta, 0, 0, 120, 40, estiloRaiz);

                        dibujarNodosRecursivo(graph, parent, rootVertex, raiz);

                        mxCompactTreeLayout layout = new mxCompactTreeLayout(graph, false);
                        layout.setLevelDistance(50);
                        layout.setNodeDistance(30);
                        layout.execute(parent);
                    } finally {
                        graph.getModel().endUpdate();
                    }
                }

            } catch (Exception ex) {
                // Si el JSON está mal escrito, lanzamos una alerta roja
                JOptionPane.showMessageDialog(frame, "❌ Error de Sintaxis:\nEl texto ingresado no respeta el formato JSON.\n\nRevisa que no falten comas, comillas o llaves.", "Error de Análisis", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Hacemos clic automático al abrir la app para que no salga en blanco
        btnGenerar.doClick();

        frame.setVisible(true);
    }

    // --- LÓGICA DE DIBUJO Y COLORES ---
    private static void dibujarNodosRecursivo(mxGraph graph, Object parent, Object parentVertex, Nodo nodoPadre) {
        for (Nodo hijo : nodoPadre.hijos) {
            String estilo = "fillColor=#E3F2FD;strokeColor=#1E88E5;fontColor=#000000;rounded=1;shadow=1;";
            if (hijo.etiqueta.startsWith("Key:")) estilo = "fillColor=#FFF9C4;strokeColor=#FBC02D;fontColor=#000000;rounded=1;shadow=1;";
            else if (hijo.etiqueta.startsWith("String:") || hijo.etiqueta.startsWith("Number:") || hijo.etiqueta.startsWith("Boolean:") || hijo.etiqueta.equals("Null")) estilo = "fillColor=#C8E6C9;strokeColor=#388E3C;fontColor=#000000;rounded=1;shadow=1;";
            else if (hijo.etiqueta.equals("Pair")) estilo = "fillColor=#E1BEE7;strokeColor=#8E24AA;fontColor=#000000;rounded=1;shadow=1;";

            Object childVertex = graph.insertVertex(parent, null, hijo.etiqueta, 0, 0, 130, 40, estilo);
            graph.insertEdge(parent, null, "", parentVertex, childVertex, "strokeColor=#9E9E9E;edgeStyle=topToBottomEdgeStyle;");

            dibujarNodosRecursivo(graph, parent, childVertex, hijo);
        }
    }
}