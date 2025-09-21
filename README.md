# Analizador Léxico para JSON Simplificado

Este proyecto implementa un analizador léxico para el lenguaje JSON simplificado según los requerimientos de la Tarea 1.

## Descripción

El analizador léxico lee un archivo de entrada con formato JSON y realiza un análisis léxico, reconociendo tokens como:
- Llaves: `{`, `}`
- Corchetes: `[`, `]`
- Cadenas: `"texto"`
- Números: `123`, `123.45`
- Valores especiales: `true`, `false`, `null`
- Signos de puntuación: `:`, `,`

Por cada token identificado, el programa imprime en la salida estándar (consola) el tipo de token correspondiente, manteniendo la estructura del documento con indentaciones adecuadas.

## Requisitos

- Java Development Kit (JDK) 8 o superior

## Instrucciones de compilación y ejecución

1. Abre una terminal PowerShell o Símbolo del sistema (CMD)
2. Navega hasta el directorio del proyecto
```
cd ruta\hacia\Tarea1-Compiladores
```
3. Compila el código fuente
```
javac AnalizadorLexicoJSON.java
```
4. Ejecuta el programa
```
java AnalizadorLexicoJSON fuente.txt
```

Si no especificas un archivo de entrada, el programa buscará por defecto un archivo llamado `fuente.txt` en el directorio actual.

## Estructura 

- `AnalizadorLexicoJSON.java`: Contiene el código fuente del analizador léxico
- `fuente.txt`: Archivo de entrada con formato JSON para analizar

## Funcionalidades implementadas

- Reconocimiento de tokens del lenguaje JSON simplificado
- Manejo de comentarios (// hasta final de línea)
- Indentación apropiada de la salida para visualizar la estructura del documento
- Detección y reporte de errores léxicos
