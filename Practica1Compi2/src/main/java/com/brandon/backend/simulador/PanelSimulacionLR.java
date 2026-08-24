/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.simulador;

import com.brandon.frontend.simulacion.PanelEstadoPila;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 *
 * @author brandon
 */
public class PanelSimulacionLR extends JPanel {
    private JPanel panelPasos;
    private JTextArea logArea;
    private JButton btnAtras;
    private JButton btnSiguiente;

    private List<PasoSimulacion> historial;
    private int indiceActual = 0;

    public PanelSimulacionLR() {
        setLayout(new BorderLayout(10, 10));

        // CONTENEDOR CENTRAL (ESTADOS VISUALES)
        panelPasos = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panelPasos.setBackground(Color.WHITE);
        JScrollPane scrollPasos = new JScrollPane(panelPasos);
        scrollPasos.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        // CONTENEDOR INFERIOR (LOG Y NAVEGACIÓN)
        JPanel panelInferior = new JPanel(new BorderLayout(5, 5));
        
        logArea = new JTextArea(5, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollLog = new JScrollPane(logArea);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        btnAtras = new JButton("◄ Atrás");
        btnSiguiente = new JButton("Siguiente ►");

        btnAtras.setEnabled(false);
        btnSiguiente.setEnabled(false);

        btnAtras.addActionListener(e -> navegar(-1));
        btnSiguiente.addActionListener(e -> navegar(1));

        panelBotones.add(btnAtras);
        panelBotones.add(btnSiguiente);

        panelInferior.add(panelBotones, BorderLayout.NORTH);
        panelInferior.add(scrollLog, BorderLayout.CENTER);

        add(scrollPasos, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    public void cargarSimulacion(String codigo) {
        panelPasos.removeAll();
        logArea.setText("");
        indiceActual = 0;

        historial = SimuladorCodexLatinus.generarPasos(codigo);

        if (!historial.isEmpty()) {
            mostrarHastaPaso(0);
        }

        actualizarBotones();
        panelPasos.revalidate();
        panelPasos.repaint();
    }

    private void navegar(int direccion) {
        indiceActual += direccion;
        if (indiceActual < 0) indiceActual = 0;
        if (indiceActual >= historial.size()) indiceActual = historial.size() - 1;

        mostrarHastaPaso(indiceActual);
        actualizarBotones();
    }

    private void mostrarHastaPaso(int limite) {
        panelPasos.removeAll();
        StringBuilder logText = new StringBuilder();

        for (int i = 0; i <= limite; i++) {
            PasoSimulacion paso = historial.get(i);
            panelPasos.add(new PanelEstadoPila(paso));
            logText.append("Paso ").append(paso.getNumeroPaso()).append(": ")
                   .append(paso.getLogDetalle()).append("\n");
        }

        logArea.setText(logText.toString());
        logArea.setCaretPosition(logArea.getDocument().getLength()); // Auto-scroll al último log

        panelPasos.revalidate();
        panelPasos.repaint();
    }

    private void actualizarBotones() {
        if (historial == null || historial.isEmpty()) {
            btnAtras.setEnabled(false);
            btnSiguiente.setEnabled(false);
            return;
        }
        btnAtras.setEnabled(indiceActual > 0);
        btnSiguiente.setEnabled(indiceActual < historial.size() - 1);
    }
}
