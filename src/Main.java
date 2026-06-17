private static final String GAMES_PATH = "C:/Games2";

void main() {
    createMainDirectory();
    createGameStructure();
    List<String> savedFiles = serializeAndArchive();
    deserializeAndUnzip(savedFiles);
}

private static void createMainDirectory() {
    File mainDir = new File(GAMES_PATH);
    if (!mainDir.exists()) {
        boolean created = mainDir.mkdirs();
        if (created) {
            IO.println("✓ Создана основная папка: " + GAMES_PATH);
        } else {
            IO.println("✗ Не удалось создать папку: " + GAMES_PATH);
        }
    } else {
        IO.println("✓ Папка уже существует: " + GAMES_PATH);
    }
    IO.println();
}

private static void createGameStructure() {
    IO.println("=== ЧАСТЬ 1: Создание структуры папок и файлов ===\n");
    StringBuilder log = getLog();

    List<String> files = List.of(
            GAMES_PATH + "/src/main/Main.java",
            GAMES_PATH + "/src/main/Utils.java",
            GAMES_PATH + "/temp/temp.txt"
    );

    for (String filePath : files) {
        createFile(filePath, log);
    }

    writeLogToFile(log.toString());
    IO.println();
}

private static StringBuilder getLog() {
    StringBuilder log;
    log = new StringBuilder();

    List<String> directories = List.of(
            GAMES_PATH + "/src",
            GAMES_PATH + "/res",
            GAMES_PATH + "/savegames",
            GAMES_PATH + "/temp",
            GAMES_PATH + "/src/main",
            GAMES_PATH + "/src/test",
            GAMES_PATH + "/res/drawables",
            GAMES_PATH + "/res/vectors",
            GAMES_PATH + "/res/icons"
    );


    for (String dirPath : directories) {
        createDirectory(dirPath, log);
    }
    return log;
}

private static void createDirectory(String path, StringBuilder log) {
    File directory = new File(path);
    if (directory.exists()) {
        String message = "✓ Директория уже существует: " + path;
        log.append(message).append("\n");
        IO.println(message);
    } else {
        boolean created = directory.mkdirs();
        String message;
        if (created) {
            message = "✓ Директория создана: " + path;
        } else {
            message = "✗ Ошибка создания директории: " + path;
        }
        log.append(message).append("\n");
        IO.println(message);
    }
}

private static void createFile(String path, StringBuilder log) {
    File file = new File(path);
    try {
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            boolean created = parentDir.mkdirs();
            if (!created) {
                String message = "✗ Не удалось создать родительскую директорию: " + parentDir.getPath();
                log.append(message).append("\n");
                IO.println(message);
                return;
            }
        }

        if (file.createNewFile()) {
            String message = "✓ Файл создан: " + path;
            log.append(message).append("\n");
            IO.println(message);
        } else {
            String message = "✓ Файл уже существует: " + path;
            log.append(message).append("\n");
            IO.println(message);
        }
    } catch (IOException e) {
        String message = "✗ IOException при создании файла " + path + ": " + e.getMessage();
        log.append(message).append("\n");
        IO.println(message);
    }
}

private static void writeLogToFile(String logContent) {
    String logPath = GAMES_PATH + "/temp/temp.txt";
    try (FileWriter writer = new FileWriter(logPath)) {
        writer.write(logContent);
        IO.println("\n✓ Лог успешно записан в файл: " + logPath);
    } catch (IOException e) {
        IO.println("✗ Ошибка при записи лога: " + e.getMessage());
    }
}

private static List<String> serializeAndArchive() {
    IO.println("=== ЧАСТЬ 2: Сериализация и архивация ===\n");

    List<GameProgress> progresses = List.of(
            new GameProgress(100, 5, 1, 10.5),
            new GameProgress(85, 8, 2, 25.3),
            new GameProgress(60, 12, 3, 45.7)
    );

    List<String> filesToZip = new ArrayList<>();

    for (int i = 0; i < progresses.size(); i++) {
        String savePath = GAMES_PATH + "/savegames/save" + (i + 1) + ".dat";
        filesToZip.add(savePath);
        saveGame(savePath, progresses.get(i));
    }

    String zipPath = GAMES_PATH + "/savegames/saves.zip";
    zipFiles(zipPath, filesToZip);

    deleteOriginalFiles(filesToZip);

    IO.println();
    return filesToZip;
}

private static void saveGame(String filePath, GameProgress progress) {
    File file = new File(filePath);
    File parentDir = file.getParentFile();
    if (parentDir != null && !parentDir.exists()) {
        boolean created = parentDir.mkdirs();
        if (!created) {
            IO.println("✗ Не удалось создать директорию для сохранения: " + filePath);
            return;
        }
    }

    try (FileOutputStream fos = new FileOutputStream(filePath);
         ObjectOutputStream oos = new ObjectOutputStream(fos)) {
        oos.writeObject(progress);
        IO.println("✓ Игра сохранена: " + filePath);
        IO.println("  Содержимое: " + progress);
    } catch (IOException e) {
        IO.println("✗ Ошибка при сохранении игры: " + e.getMessage());
    }
}

private static void zipFiles(String zipPath, List<String> filesToZip) {
    IO.println("\nСоздание архива: " + zipPath);

    File zipFile = new File(zipPath);
    File parentDir = zipFile.getParentFile();
    if (parentDir != null && !parentDir.exists()) {
        boolean created = parentDir.mkdirs();
        if (!created) {
            IO.println("✗ Не удалось создать директорию для архива");
            return;
        }
    }

    try (FileOutputStream fos = new FileOutputStream(zipPath);
         ZipOutputStream zos = new ZipOutputStream(fos)) {

        for (String filePath : filesToZip) {
            File file = new File(filePath);
            if (!file.exists()) {
                IO.println("✗ Файл не существует: " + filePath);
                continue;
            }

            try (FileInputStream fis = new FileInputStream(file)) {
                ZipEntry zipEntry = new ZipEntry(file.getName());
                zos.putNextEntry(zipEntry);

                byte[] buffer = new byte[1024];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    zos.write(buffer, 0, length);
                }

                zos.closeEntry();
                IO.println("✓ Файл добавлен в архив: " + file.getName());
            } catch (IOException e) {
                IO.println("✗ Ошибка при добавлении файла " + filePath + ": " + e.getMessage());
            }
        }
        IO.println("✓ Архив успешно создан: " + zipPath);
    } catch (IOException e) {
        IO.println("✗ Ошибка при создании архива: " + e.getMessage());
    }
}

private static void deleteOriginalFiles(List<String> filesToDelete) {
    IO.println("\nУдаление оригинальных файлов:");
    for (String filePath : filesToDelete) {
        File file = new File(filePath);
        if (file.delete()) {
            IO.println("✓ Файл удален: " + filePath);
        } else {
            IO.println("✗ Не удалось удалить файл: " + filePath);
        }
    }
}

private static void deserializeAndUnzip(List<String> savedFiles) {
    IO.println("=== ЧАСТЬ 3: Десериализация и распаковка ===\n");

    String zipPath = GAMES_PATH + "/savegames/saves.zip";
    String extractPath = GAMES_PATH + "/savegames";

    openZip(zipPath, extractPath);

    if (savedFiles != null && !savedFiles.isEmpty()) {
        String fileName = new File(savedFiles.getFirst()).getName();
        String saveFilePath = extractPath + "/" + fileName;
        GameProgress loadedProgress = openProgress(saveFilePath);

        if (loadedProgress != null) {
            IO.println("\n=== СОСТОЯНИЕ СОХРАНЕННОЙ ИГРЫ ===");
            IO.println(loadedProgress);
        }
    }
}

private static void openZip(String zipPath, String extractFolder) {
    IO.println("Распаковка архива: " + zipPath);

    File zipFile = new File(zipPath);
    if (!zipFile.exists()) {
        IO.println("✗ Архив не существует: " + zipPath);
        return;
    }

    try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipPath))) {
        ZipEntry entry;
        byte[] buffer = new byte[1024];

        while ((entry = zis.getNextEntry()) != null) {
            String fileName = entry.getName();
            File newFile = new File(extractFolder + "/" + fileName);

            File parentDir = newFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    IO.println("✗ Не удалось создать директорию: " + parentDir.getPath());
                    continue;
                }
            }

            try (FileOutputStream fos = new FileOutputStream(newFile)) {
                int length;
                while ((length = zis.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
            }

            zis.closeEntry();
            IO.println("✓ Файл распакован: " + newFile.getAbsolutePath());
        }
        IO.println("✓ Архив успешно распакован в: " + extractFolder);
    } catch (IOException e) {
        IO.println("✗ Ошибка при распаковке архива: " + e.getMessage());
    }
}

private static GameProgress openProgress(String filePath) {
    IO.println("\nДесериализация файла: " + filePath);

    File file = new File(filePath);
    if (!file.exists()) {
        IO.println("✗ Файл не существует: " + filePath);
        return null;
    }

    try (FileInputStream fis = new FileInputStream(filePath);
         ObjectInputStream ois = new ObjectInputStream(fis)) {
        GameProgress progress = (GameProgress) ois.readObject();
        IO.println("✓ Файл успешно десериализован");
        return progress;
    } catch (IOException | ClassNotFoundException e) {
        IO.println("✗ Ошибка при десериализации файла: " + e.getMessage());
        return null;
    }
}