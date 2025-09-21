import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AnalizadorLexicoJSON {
    // Patrones para reconocer tokens
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("^\\s+");
    private static final Pattern STRING_PATTERN = Pattern.compile("^\"[^\"]*\"");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("^\\d+(\\.\\d+)?([eE][+-]?\\d+)?");
    
    private String input;
    private int position;
    private int line;
    private int column;
    private StringBuilder output;
    private int indentLevel;
    
    public AnalizadorLexicoJSON() {
        this.output = new StringBuilder();
        this.indentLevel = 0;
    }
    
    public String analizar(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            
            this.input = content.toString();
            this.position = 0;
            this.line = 1;
            this.column = 1;
            
            analizarTokens();
            
            return this.output.toString();
        } catch (IOException e) {
            return "Error al leer el archivo: " + e.getMessage();
        }
    }
      private void analizarTokens() {
        while (position < input.length()) {
            char currentChar = input.charAt(position);
            
            // Ignorar comentarios
            if (currentChar == '/' && position + 1 < input.length() && input.charAt(position + 1) == '/') {
                consumeUntil('\n');
                continue;
            }
            
            // Manejar espacios en blanco
            if (Character.isWhitespace(currentChar)) {
                consumePattern(WHITESPACE_PATTERN);
                continue;
            }
            
            // Verificar si hemos llegado al final del archivo
            if (position >= input.length()) {
                break;
            }
            
            // Reconocer tokens
            if (currentChar == '{') {
                addToken("L_LLAVE");
                consumeChar();
                indentLevel++;
            } else if (currentChar == '}') {
                indentLevel--;
                addToken("R_LLAVE");
                consumeChar();
            } else if (currentChar == '[') {
                addToken("L_CORCHETE");
                consumeChar();
                indentLevel++;
            } else if (currentChar == ']') {
                indentLevel--;
                addToken("R_CORCHETE");
                consumeChar();
            } else if (currentChar == ',') {
                addToken("COMA");
                consumeChar();
            } else if (currentChar == ':') {
                addToken("DOS_PUNTOS");
                consumeChar();
            } else if (currentChar == '"') {
                // Reconocer cadenas
                String string = consumePattern(STRING_PATTERN);
                addToken("STRING");
            } else if (Character.isDigit(currentChar)) {
                // Reconocer números
                String number = consumePattern(NUMBER_PATTERN);
                addToken("NUMBER");            } else if (checkKeyword("true")) {
                addToken("PR_TRUE");
            } else if (checkKeyword("false")) {
                addToken("PR_FALSE");
            } else if (checkKeyword("null")) {
                addToken("PR_NULL");
            } else {
                // Carácter no reconocido, reportar error
                System.err.println("Error: Carácter no reconocido '" + currentChar + "' en línea " + line + ", columna " + column);
                consumeChar();
            }
        }
    }    private void addToken(String tokenType) {
        // Para R_CORCHETE y R_LLAVE, agregar en línea nueva con indentación adecuada
        if (tokenType.equals("R_LLAVE") || tokenType.equals("R_CORCHETE")) {
            output.append("\n");
            for (int i = 0; i < indentLevel; i++) {
                output.append("\t");
            }
            output.append(tokenType);
        } else {
            // Para DOS_PUNTOS, solo agregar espacio después
            if (tokenType.equals("DOS_PUNTOS")) {
                output.append(" " + tokenType + " ");
            } else {
                // Para otros tokens, agregar en nueva línea con indentación adecuada
                if (output.length() > 0 && output.charAt(output.length() - 1) != '\n') {
                    output.append("\n");
                }
                
                for (int i = 0; i < indentLevel; i++) {
                    output.append("\t");
                }
                output.append(tokenType);
                
                // Nueva línea después de COMA
                if (tokenType.equals("COMA")) {
                    output.append("\n");
                } else {
                    // Espacio después de otros tokens que no son COMA ni R_LLAVE/R_CORCHETE
                    if (!tokenType.equals("DOS_PUNTOS")) {
                        output.append(" ");
                    }
                }
            }
        }
    }
    
    private void consumeChar() {
        if (position < input.length()) {
            char c = input.charAt(position);
            position++;
            column++;
            
            if (c == '\n') {
                line++;
                column = 1;
            }
        }
    }
    
    private String consumePattern(Pattern pattern) {
        Matcher matcher = pattern.matcher(input.substring(position));
        if (matcher.find()) {
            String match = matcher.group();
            for (int i = 0; i < match.length(); i++) {
                consumeChar();
            }
            return match;
        }
        return "";
    }
    
    private void consumeUntil(char endChar) {
        while (position < input.length() && input.charAt(position) != endChar) {
            consumeChar();
        }
        if (position < input.length() && input.charAt(position) == endChar) {
            consumeChar(); // Consumir el carácter final
        }
    }
    
    private boolean checkKeyword(String keyword) {
        if (position + keyword.length() <= input.length()) {
            String potentialKeyword = input.substring(position, position + keyword.length());
            if (potentialKeyword.equals(keyword)) {
                // Verificar que sea una palabra completa
                boolean isWord = position + keyword.length() >= input.length() || 
                                !Character.isLetterOrDigit(input.charAt(position + keyword.length()));
                if (isWord) {
                    for (int i = 0; i < keyword.length(); i++) {
                        consumeChar();
                    }
                    return true;
                }
            }
        }
        return false;
    }
    
    public static void main(String[] args) {
        String inputFile;
        
        if (args.length >= 1) {
            inputFile = args[0];
        } else {
            // Usar archivo por defecto si no se especifica
            inputFile = "fuente.txt";
            System.out.println("Usando archivo por defecto: " + inputFile);
        }
        
        AnalizadorLexicoJSON analizador = new AnalizadorLexicoJSON();
        String resultado = analizador.analizar(inputFile);
        
        System.out.println("Resultado");
        System.out.println(resultado);
    }
}
