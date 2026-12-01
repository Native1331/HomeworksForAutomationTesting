import java.util.*;

public class ComparatorTasks {

    // Задача 1: сортировка по модулю по убыванию
    static void sortByAbs() {
        Integer[] numbers = {-900, 783, 650, -500, -400, 321};
        Arrays.sort(numbers, Comparator.<Integer>comparingInt(Math::abs).reversed());
        System.out.println(Arrays.toString(numbers));
        // [-900, 783, 650, -500, -400, 321]
    }

    // Задача 2: строки с sudo — выше остальных
    static void sortSudo() {
        List<String> lines = new ArrayList<>(List.of(
                "cat file", "sudo apt update", "ls -la", "sudo reboot"));

        Comparator<String> sudoFirst = (a, b) -> {
            boolean aHas = a.contains("sudo");
            boolean bHas = b.contains("sudo");
            if (aHas == bHas) return 0;
            return aHas ? -1 : 1;
        };

        lines.sort(sudoFirst);
        lines.forEach(System.out::println);
    }

    // Задача 3: количество элементов больше 5
    static long countGreaterThanFive(Collection<Integer> collection) {
        return collection.stream()
                .filter(n -> n > 5)
                .count();
    }

    // Задача 4: массив строк -> массив Integer, нечисла удаляются
    static Integer[] toIntegers(String[] strings) {
        return Arrays.stream(strings)
                .filter(s -> s != null && s.matches("-?\\d+"))
                .map(Integer::parseInt)
                .toArray(Integer[]::new);
    }

    public static void main(String[] args) {
        sortByAbs();
        System.out.println("---");

        sortSudo();
        System.out.println("---");

        List<Integer> nums = List.of(1, 7, 10, 3, 5, 12);
        System.out.println(countGreaterThanFive(nums)); // 3

        String[] input = {"12", "abc", "-7", "3.14", "42", ""};
        System.out.println(Arrays.toString(toIntegers(input))); // [12, -7, 42]
    }
}
