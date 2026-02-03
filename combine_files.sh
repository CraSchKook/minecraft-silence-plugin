#!/bin/bash

# Папка проекта
PROJECT_DIR="F:/Prog_pc/Prog/JAVA_minecraft/silence"

# Итоговый файл
OUTPUT_FILE="$PROJECT_DIR/all_files_combined.txt"

# Список файлов
FILES=(
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/core/ProximityService.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/core/VisibilityController.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/listener/DeathListener.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/listener/JoinQuitListener.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/listener/LocalChatListener.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/listener/PrivateMessageListener.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/tabcomplete/PrivateMessageTabCompleter.java"
"$PROJECT_DIR/src/main/java/ru/freekiss/silence/Silence.java"
"$PROJECT_DIR/src/main/resources/plugin.yml"
"$PROJECT_DIR/src/main/resources/config.yml"
"$PROJECT_DIR/pom.xml"
)

# Создаём/очищаем итоговый файл
> "$OUTPUT_FILE"

# Объединяем файлы
for FILE in "${FILES[@]}"; do
    if [ -f "$FILE" ]; then
        echo -e "\n\n=== FILE: $FILE ===\n\n" >> "$OUTPUT_FILE"
        cat "$FILE" >> "$OUTPUT_FILE"
    else
        echo -e "\n\n=== FILE NOT FOUND: $FILE ===\n\n" >> "$OUTPUT_FILE"
    fi
done

echo "Все файлы объединены в $OUTPUT_FILE"
