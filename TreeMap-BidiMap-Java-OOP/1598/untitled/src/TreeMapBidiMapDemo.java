import java.util.*;

// Интерфейс
interface BidiMap<K, V> {
    void put(K key, V value);
    V get(K key);
    K getKey(V value);
    void removeByKey(K key);
    void removeByValue(V value);
    boolean containsKey(K key);
    boolean containsValue(V value);
    int size();
    boolean isEmpty();
    void clear();
    Set<K> keySet();
    Set<V> values();
}


public class TreeMapBidiMapDemo {


    static class CustomTreeMap<K extends Comparable<K>, V> {
        private static class Node<K, V> {
            K key;
            V value;
            Node<K, V> left, right;

            Node(K key, V value) {
                this.key = key;
                this.value = value;
                this.left = this.right = null;
            }
        }

        private Node<K, V> root;
        private int size;

        public CustomTreeMap() {
            root = null;
            size = 0;
        }

        public void put(K key, V value) {
            root = put(root, key, value);
        }

        private Node<K, V> put(Node<K, V> node, K key, V value) {
            if (node == null) {
                size++;
                return new Node<>(key, value);
            }

            int cmp = key.compareTo(node.key);
            if (cmp < 0) {
                node.left = put(node.left, key, value);
            } else if (cmp > 0) {
                node.right = put(node.right, key, value);
            } else {
                node.value = value;
            }

            return node;
        }

        public V get(K key) {
            Node<K, V> node = get(root, key);
            return node == null ? null : node.value;
        }

        private Node<K, V> get(Node<K, V> node, K key) {
            if (node == null) return null;

            int cmp = key.compareTo(node.key);
            if (cmp < 0) return get(node.left, key);
            if (cmp > 0) return get(node.right, key);
            return node;
        }

        public boolean containsKey(K key) {
            return get(key) != null;
        }

        public void remove(K key) {
            root = remove(root, key);
        }

        private Node<K, V> remove(Node<K, V> node, K key) {
            if (node == null) return null;

            int cmp = key.compareTo(node.key);
            if (cmp < 0) {
                node.left = remove(node.left, key);
            } else if (cmp > 0) {
                node.right = remove(node.right, key);
            } else {
                if (node.left == null) {
                    size--;
                    return node.right;
                } else if (node.right == null) {
                    size--;
                    return node.left;
                }

                Node<K, V> temp = findMin(node.right);
                node.key = temp.key;
                node.value = temp.value;
                node.right = remove(node.right, temp.key);
            }

            return node;
        }

        private Node<K, V> findMin(Node<K, V> node) {
            while (node.left != null) {
                node = node.left;
            }
            return node;
        }

        public int size() {
            return size;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public void clear() {
            root = null;
            size = 0;
        }

        public Set<K> keySet() {
            Set<K> keys = new TreeSet<>();
            inOrderTraversal(root, keys);
            return keys;
        }

        private void inOrderTraversal(Node<K, V> node, Set<K> keys) {
            if (node != null) {
                inOrderTraversal(node.left, keys);
                keys.add(node.key);
                inOrderTraversal(node.right, keys);
            }
        }

        public List<V> values() {
            List<V> values = new ArrayList<>();
            inOrderValues(root, values);
            return values;
        }

        private void inOrderValues(Node<K, V> node, List<V> values) {
            if (node != null) {
                inOrderValues(node.left, values);
                values.add(node.value);
                inOrderValues(node.right, values);
            }
        }

        public void display() {
            System.out.println("TreeMap contents:");
            display(root, 0);
            System.out.println();
        }

        private void display(Node<K, V> node, int level) {
            if (node != null) {
                display(node.right, level + 1);
                for (int i = 0; i < level; i++) {
                    System.out.print("    ");
                }
                System.out.println(node.key + "=" + node.value);
                display(node.left, level + 1);
            }
        }
    }

    // Реализация BidiMap
    static class CustomBidiMap<K, V> implements BidiMap<K, V> {
        private Map<K, V> keyToValue;
        private Map<V, K> valueToKey;

        public CustomBidiMap() {
            keyToValue = new HashMap<>();
            valueToKey = new HashMap<>();
        }

        @Override
        public void put(K key, V value) {
            if (keyToValue.containsKey(key)) {
                V oldValue = keyToValue.get(key);
                valueToKey.remove(oldValue);
            }
            if (valueToKey.containsKey(value)) {
                K oldKey = valueToKey.get(value);
                keyToValue.remove(oldKey);
            }

            keyToValue.put(key, value);
            valueToKey.put(value, key);
        }

        @Override
        public V get(K key) {
            return keyToValue.get(key);
        }

        @Override
        public K getKey(V value) {
            return valueToKey.get(value);
        }

        @Override
        public void removeByKey(K key) {
            if (keyToValue.containsKey(key)) {
                V value = keyToValue.get(key);
                keyToValue.remove(key);
                valueToKey.remove(value);
            }
        }

        @Override
        public void removeByValue(V value) {
            if (valueToKey.containsKey(value)) {
                K key = valueToKey.get(value);
                valueToKey.remove(value);
                keyToValue.remove(key);
            }
        }

        @Override
        public boolean containsKey(K key) {
            return keyToValue.containsKey(key);
        }

        @Override
        public boolean containsValue(V value) {
            return valueToKey.containsKey(value);
        }

        @Override
        public int size() {
            return keyToValue.size();
        }

        @Override
        public boolean isEmpty() {
            return keyToValue.isEmpty();
        }

        @Override
        public void clear() {
            keyToValue.clear();
            valueToKey.clear();
        }

        @Override
        public Set<K> keySet() {
            return new HashSet<>(keyToValue.keySet());
        }

        @Override
        public Set<V> values() {
            return new HashSet<>(valueToKey.keySet());
        }

        public void display() {
            System.out.println("BidiMap contents:");
            for (Map.Entry<K, V> entry : keyToValue.entrySet()) {
                System.out.println("  " + entry.getKey() + " <-> " + entry.getValue());
            }
            System.out.println();
        }
    }

    // Консольное приложение
    private Scanner scanner;
    private CustomTreeMap<Integer, String> treeMap;
    private CustomBidiMap<String, Integer> bidiMap;

    public TreeMapBidiMapDemo() {
        scanner = new Scanner(System.in);
        treeMap = new CustomTreeMap<>();
        bidiMap = new CustomBidiMap<>();
    }

    public void run() {
        System.out.println(" Демонстрация TreeMap и BidiMap ");
        System.out.println("Все реализации находятся в одном файле\n");

        while (true) {
            displayMainMenu();
            int choice = getIntInput("Выберите действие: ");

            switch (choice) {
                case 1 -> demoTreeMap();
                case 2 -> demoBidiMap();
                case 3 -> runAutomatedTests();
                case 4 -> {
                    System.out.println("Выход из программы.");
                    return;
                }
                default -> System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n ГЛАВНОЕ МЕНЮ ");
        System.out.println("1. Демонстрация TreeMap");
        System.out.println("2. Демонстрация BidiMap");
        System.out.println("3. Автоматические тесты");
        System.out.println("4. Выход");
    }

    private void demoTreeMap() {
        System.out.println("\n ДЕМОНСТРАЦИЯ TREEMAP ");


        CustomTreeMap<Integer, String> demoTreeMap = new CustomTreeMap<>();

        System.out.println("Добавляем элементы в TreeMap...");
        demoTreeMap.put(50, "Root");
        demoTreeMap.put(30, "Left Child");
        demoTreeMap.put(70, "Right Child");
        demoTreeMap.put(20, "Left-Left");
        demoTreeMap.put(40, "Left-Right");
        demoTreeMap.put(60, "Right-Left");
        demoTreeMap.put(80, "Right-Right");
        demoTreeMap.put(10, "Left-Left-Left");
        demoTreeMap.put(25, "Left-Left-Right");

        demoTreeMap.display();

        System.out.println("Поиск элементов:");
        System.out.println("  Ключ 40: " + demoTreeMap.get(40));
        System.out.println("  Ключ 100: " + demoTreeMap.get(100));

        System.out.println("\nПроверка наличия ключей:");
        System.out.println("  Содержит ключ 25: " + demoTreeMap.containsKey(25));
        System.out.println("  Содержит ключ 99: " + demoTreeMap.containsKey(99));

        System.out.println("\nМножества ключей и значений:");
        System.out.println("  Ключи: " + demoTreeMap.keySet());
        System.out.println("  Значения: " + demoTreeMap.values());

        System.out.println("\nРазмер TreeMap: " + demoTreeMap.size());

        System.out.println("\nУдаляем ключ 30");
        demoTreeMap.remove(30);
        demoTreeMap.display();

        System.out.println("Обновляем значение для ключа 40");
        demoTreeMap.put(40, "Updated Left-Right");
        demoTreeMap.display();

        waitForEnter();
    }

    private void demoBidiMap() {
        System.out.println("\n ДЕМОНСТРАЦИЯ BIDIMAP ");

        // Создаем новую BidiMap для демонстрации
        CustomBidiMap<String, String> demoBidiMap = new CustomBidiMap<>();

        System.out.println("Добавляем элементы в BidiMap");
        demoBidiMap.put("user1", "user1@example.com");
        demoBidiMap.put("user2", "user2@example.com");
        demoBidiMap.put("user3", "user3@example.com");
        demoBidiMap.put("admin", "admin@system.com");

        demoBidiMap.display();

        System.out.println("Двунаправленный поиск:");
        System.out.println("  По ключу 'user1': " + demoBidiMap.get("user1"));
        System.out.println("  По значению 'admin@system.com': " + demoBidiMap.getKey("admin@system.com"));

        System.out.println("\nПроверка наличия:");
        System.out.println("  Содержит ключ 'user2': " + demoBidiMap.containsKey("user2"));
        System.out.println("  Содержит значение 'unknown@email.com': " + demoBidiMap.containsValue("unknown@email.com"));

        System.out.println("\nДемонстрация уникальности:");
        System.out.println("Добавляем 'newuser' с существующим email 'user2@example.com'...");
        demoBidiMap.put("newuser", "user2@example.com");
        demoBidiMap.display();

        System.out.println("Добавляем 'user3' с новым email 'updated@email.com'...");
        demoBidiMap.put("user3", "updated@email.com");
        demoBidiMap.display();

        System.out.println("Удаляем по ключу 'admin'...");
        demoBidiMap.removeByKey("admin");
        demoBidiMap.display();

        System.out.println("Удаляем по значению 'updated@email.com'...");
        demoBidiMap.removeByValue("updated@email.com");
        demoBidiMap.display();

        System.out.println("Множества:");
        System.out.println("  Ключи: " + demoBidiMap.keySet());
        System.out.println("  Значения: " + demoBidiMap.values());

        System.out.println("Размер BidiMap: " + demoBidiMap.size());

        waitForEnter();
    }

    private void runAutomatedTests() {
        System.out.println("\n АВТОМАТИЧЕСКИЕ ТЕСТЫ ");

        testTreeMap();
        testBidiMap();

        System.out.println("Все тесты пройдены успешно!");
        waitForEnter();
    }

    private void testTreeMap() {
        System.out.println("\nТестирование TreeMap");
        CustomTreeMap<Integer, String> testMap = new CustomTreeMap<>();


        testMap.put(5, "Five");
        testMap.put(3, "Three");
        testMap.put(7, "Seven");
        testMap.put(1, "One");
        testMap.put(9, "Nine");

        assert testMap.size() == 5 : "Неверный размер после добавления";
        assert "Five".equals(testMap.get(5)) : "Ошибка получения элемента";
        assert testMap.containsKey(3) : "Ошибка проверки наличия ключа";


        testMap.remove(3);
        assert testMap.size() == 4 : "Неверный размер после удаления";
        assert !testMap.containsKey(3) : "Ключ не удален";


        testMap.put(5, "Updated Five");
        assert "Updated Five".equals(testMap.get(5)) : "Ошибка обновления значения";


        testMap.clear();
        assert testMap.isEmpty() : "Ошибка очистки";

        System.out.println("✓ TreeMap тесты пройдены");
    }

    private void testBidiMap() {
        System.out.println("--- Тестирование BidiMap ---");
        CustomBidiMap<Integer, String> testMap = new CustomBidiMap<>();


        testMap.put(1, "One");
        testMap.put(2, "Two");
        testMap.put(3, "Three");

        assert testMap.size() == 3 : "Неверный размер BidiMap";
        assert "One".equals(testMap.get(1)) : "Ошибка получения по ключу";
        assert Integer.valueOf(2).equals(testMap.getKey("Two")) : "Ошибка получения по значению";


        testMap.put(4, "One"); // Должен заменить пару 1->One
        assert testMap.get(1) == null : "Старая пара не удалена";
        assert Integer.valueOf(4).equals(testMap.getKey("One")) : "Не установлена новая пара";


        testMap.removeByKey(2);
        assert testMap.get(2) == null : "Ошибка удаления по ключу";

        testMap.removeByValue("Three");
        assert testMap.getKey("Three") == null : "Ошибка удаления по значению";

        System.out.println("✓ BidiMap тесты пройдены");
    }

    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Пожалуйста, введите целое число.");
            }
        }
    }

    private void waitForEnter() {
        System.out.print("\nНажмите Enter для продолжения");
        scanner.nextLine();
    }


    public static void main(String[] args) {
        TreeMapBidiMapDemo app = new TreeMapBidiMapDemo();
        app.run();
    }
}