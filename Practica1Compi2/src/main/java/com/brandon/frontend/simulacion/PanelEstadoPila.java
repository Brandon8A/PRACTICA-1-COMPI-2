/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.frontend.simulacion;

import com.brandon.backend.simulador.PasoSimulacion;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

/**
 *
 * @author brandon
 */
public class PanelEstadoPila extends JPanel{
    private PasoSimulacion paso;

    public PanelEstadoPila(PasoSimulacion paso) {
        this.paso = paso;
        this.setPreferredSize(new Dimension(100, 260));
        this.setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Título del número de paso
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(Color.BLACK);
        g2.drawString(String.valueOf(paso.getNumeroPaso()), getWidth() / 2 - 5, 20);

        // 2. Fondo amarillo de la pila
        int x = 10;
        int y = 30;
        int ancho = getWidth() - 20;
        int alto = 180;
        g2.setColor(new Color(253, 245, 230));
        g2.fillRoundRect(x, y, ancho, alto, 15, 15);
        g2.setColor(new Color(220, 200, 160));
        g2.drawRoundRect(x, y, ancho, alto, 15, 15);

        // 3. Dibujar elementos de la pila (de abajo hacia arriba)
        List<String> elementos = paso.getElementosPila();
        if (elementos.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(Color.BLACK);
            g2.drawString("Pila", x + 25, y + 80);
            g2.drawString("Vacía", x + 22, y + 100);
        } else {
            int blockHeight = 28;
            int currentY = y + alto - blockHeight - 8;

            for (String elem : elementos) {
                // Color azul si es no terminal, rojo suave si es terminal
                boolean esNoTerminal = elem.equals("E") || elem.equals("T") || elem.equals("F") || elem.equals("programa");
                Color bgBlock = esNoTerminal ? new Color(220, 235, 252) : new Color(252, 210, 210);
                Color borderBlock = esNoTerminal ? new Color(150, 180, 230) : new Color(230, 150, 150);

                g2.setColor(bgBlock);
                g2.fillRoundRect(x + 8, currentY, ancho - 16, blockHeight - 2, 8, 8);
                g2.setColor(borderBlock);
                g2.drawRoundRect(x + 8, currentY, ancho - 16, blockHeight - 2, 8, 8);

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int textX = x + 8 + (ancho - 16 - fm.stringWidth(elem)) / 2;
                int textY = currentY + (blockHeight - 2 + fm.getAscent()) / 2 - 2;
                g2.drawString(elem, textX, textY);

                currentY -= blockHeight;
            }
        }

        // 4. Etiqueta de la Acción (shift / reduce / accept)
        String accion = paso.getAccion();
        Color bgAccion = accion.startsWith("shift") ? new Color(220, 245, 220) :
                         accion.startsWith("reduce") ? new Color(240, 225, 245) : new Color(255, 230, 200);

        g2.setColor(bgAccion);
        g2.fillRoundRect(x - 5, y + alto + 8, ancho + 10, 24, 6, 6);
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(accion)) / 2;
        g2.drawString(accion, textX, y + alto + 24);
    }
}
