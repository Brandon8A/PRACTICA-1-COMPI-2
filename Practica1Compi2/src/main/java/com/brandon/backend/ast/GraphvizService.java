/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.ast;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author brandon
 */
public class GraphvizService {
    public static File generarImagenAST(String dotContent) throws IOException, InterruptedException {
        // 1. Guardar contenido DOT en archivo temporal
        File dotFile = File.createTempFile("ast_tree", ".dot");
        File pngFile = File.createTempFile("ast_tree", ".png");

        try (FileWriter writer = new FileWriter(dotFile)) {
            writer.write(dotContent);
        }

        // 2. Ejecutar comando de Graphviz (requiere que 'dot' esté instalado/agregado al PATH)
        ProcessBuilder processBuilder = new ProcessBuilder("dot", "-Tpng", dotFile.getAbsolutePath(), "-o", pngFile.getAbsolutePath());
        Process process = processBuilder.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new IOException("Error al generar la imagen con Graphviz (Código de salida: " + exitCode + ")");
        }

        return pngFile;
    }
}
