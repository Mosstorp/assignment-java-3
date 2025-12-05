import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileRenamer {

    private enum NamingStyle {
        PASCAL_CASE,
        CAMEL_CASE,
        KEBAB_CASE,
        SNAKE_CASE
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Fil- och mappdöpare ===");
        System.out.print("Ange sökväg till mapp: ");
        String path = scanner.nextLine().trim();

        File root = new File(path);
        if (!root.exists()) {
            System.out.println("Fel: Sökvägen finns inte.");
            return;
        }
        if (!root.isDirectory()) {
            System.out.println("Fel: Sökvägen är inte en mapp.");
            return;
        }

        NamingStyle style = askNamingStyle(scanner);

        System.out.println("Döper om innehållet i: " + root.getAbsolutePath());
        renameRecursively(root, style);
        System.out.println("Klart!");

        scanner.close();
    }

    private static NamingStyle askNamingStyle(Scanner scanner) {
        while (true) {
            System.out.println();
            System.out.println("Välj namnstil:");
            System.out.println("  1) PascalCase");
            System.out.println("  2) camelCase");
            System.out.println("  3) kebab-case");
            System.out.println("  4) snake_case");
            System.out.print("Val: ");

            String input = scanner.nextLine().trim().toLowerCase();

            switch (input) {
                case "1":
                case "pascal":
                case "pascalcase":
                    return NamingStyle.PASCAL_CASE;
                case "2":
                case "camel":
                case "camelcase":
                    return NamingStyle.CAMEL_CASE;
                case "3":
                case "kebab":
                case "kebab-case":
                    return NamingStyle.KEBAB_CASE;
                case "4":
                case "snake":
                case "snake_case":
                    return NamingStyle.SNAKE_CASE;
                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }

    // Döper om alla filer och undermappar (men inte root själv)
    private static void renameRecursively(File dir, NamingStyle style) {
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }

        for (File child : children) {
            if (child.isDirectory()) {
                // först ned i alla undermappar
                renameRecursively(child, style);
            }
            // sedan döper vi om filen/mappen
            renameSingle(child, style);
        }
    }

    private static void renameSingle(File file, NamingStyle style) {
        String originalName = file.getName();
        String parentPath = file.getParent();

        String newName;

        if (file.isFile()) {
            int dotIndex = originalName.lastIndexOf('.');
            String base = originalName;
            String ext = "";

            if (dotIndex > 0 && dotIndex < originalName.length() - 1) {
                base = originalName.substring(0, dotIndex);
                ext = originalName.substring(dotIndex); // inklusive punkten
            }

            String newBase = convertBaseName(base, style);
            newName = newBase.isEmpty() ? originalName : newBase + ext;
        } else {
            String newBase = convertBaseName(originalName, style);
            newName = newBase.isEmpty() ? originalName : newBase;
        }

        if (newName.equals(originalName)) {
            // inget att göra
            return;
        }

        // Hantera namnkonflikter i samma katalog
        File target = new File(parentPath, newName);
        if (target.exists()) {
            String basePart;
            String extPart = "";

            if (file.isFile()) {
                int dotIndex = newName.lastIndexOf('.');
                if (dotIndex > 0 && dotIndex < newName.length() - 1) {
                    basePart = newName.substring(0, dotIndex);
                    extPart = newName.substring(dotIndex);
                } else {
                    basePart = newName;
                }
            } else {
                basePart = newName;
            }

            int counter = 1;
            String candidate;
            do {
                candidate = basePart + "_" + counter + extPart;
                target = new File(parentPath, candidate);
                counter++;
            } while (target.exists());
        }

        boolean success = file.renameTo(target);
        if (!success) {
            System.out.println("VARNING: Kunde inte döpa om: " + file.getAbsolutePath());
        }
    }

    private static String convertBaseName(String base, NamingStyle style) {
        // Dela upp på allt som inte är bokstav eller siffra
        String[] rawParts = base.split("[^A-Za-z0-9]+");
        List<String> tokens = new ArrayList<>();

        for (String part : rawParts) {
            if (!part.isEmpty()) {
                tokens.add(part.toLowerCase());
            }
        }

        if (tokens.isEmpty()) {
            // om namnet bara bestod av konstiga tecken, behåll originalet
            return base;
        }

        switch (style) {
            case PASCAL_CASE:
                return toPascalCase(tokens);
            case CAMEL_CASE:
                return toCamelCase(tokens);
            case KEBAB_CASE:
                return String.join("-", tokens);
            case SNAKE_CASE:
                return String.join("_", tokens);
            default:
                return base;
        }
    }

    private static String toPascalCase(List<String> tokens) {
        StringBuilder sb = new StringBuilder();
        for (String token : tokens) {
            sb.append(capitalize(token));
        }
        return sb.toString();
    }

    private static String toCamelCase(List<String> tokens) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (i == 0) {
                sb.append(token.toLowerCase());
            } else {
                sb.append(capitalize(token));
            }
        }
        return sb.toString();
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) {
            return s;
        }
        if (s.length() == 1) {
            return s.toUpperCase();
        }
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
