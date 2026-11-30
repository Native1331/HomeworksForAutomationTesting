package OldHomeWork;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class Homework2 {

    @BeforeEach
    void printBeforeTest() {
        System.out.println("=====================\nTest method start");
    }

    @AfterEach
    void printAfterTest() {
        System.out.println("Test method end\n=====================");
    }

    @RepeatedTest(value = 10, name = "Повтор {currentRepetition} из {totalRepetitions}")
    @Tag("NewTest")
    void testRandomNumber() {
        Random random = new Random();
        int n = random.nextInt(1, 100);
        boolean result = MyHomework.isEven(n);
        boolean expected = n % 2 == 0;
        System.out.println("Тест. Определение чётности числа.\nСлучайное число — " + n
                + "\nЧисло чётное? " + result);

        assertThat(result)
                .as("isEven(%d) должен совпадать с проверкой n %% 2 == 0", n)
                .isEqualTo(expected);
    }

    @RepeatedTest(value = 10, name = "Повтор {currentRepetition} из {totalRepetitions}")
    @DisplayName("Тест допуска по возрасту")
    @Tag("SpecialTest")
    void testCheckAccessStatus() {
        Random random = new Random();
        int age = random.nextInt(0, 18);
        String result = MyHomework.checkAccess(age);
        String expected = "Allowed";
        System.out.println("Возраст: " + age + ", допуск: " + result);

        assertEquals(expected, result, "Допуск должен быть 'Allowed', возраст: " + age);
    }

    @Tag("SpecialTest")
    @ParameterizedTest
    @CsvSource({
            "0, Ф",
            "21, D",
            "41, C",
            "61, B",
            "81, A",
            "101, Error"
    })
    void testGetGrade(int scores, String expected) {
        assertEquals(expected, MyHomework.getGrade(scores), "Неверная оценка для " + scores);
    }

    @RepeatedTest(value = 10, name = "Повтор {currentRepetition} из {totalRepetitions}")
    @Tag("SpecialTest")
    void testIsPositive() {
        Random random = new Random();
        int n = random.nextInt(-50, 100);
        boolean result = MyHomework.isPositive(n);
        boolean expected = n >= 0;
        System.out.println("Число: " + n + ", положительное? " + result);

        assertThat(result)
                .as("isPositive(%d) должен совпадать с проверкой n >= 0", n)
                .isEqualTo(expected);
    }

    @Tag("SpecialTest")
    void testBlastOff() {
        int start = 5;
        String expected = "5 4 3 2 1 Поехали!";
        String result = MyHomework.blastOff(start);
        System.out.println("Специальный тест. Обратный отсчёт!");
        System.out.println("Ожидаемый результат: " + expected);
        System.out.println("Фактический результат: " + result);

        assertEquals(expected, result, "Обратный отсчёт от 5 неверен");
    }

    @Tag("SpecialTest")
    @ParameterizedTest
    @CsvSource({
            "5, 5 4 3 2 1 Поехали!",
            "4, 4 3 2 1 Поехали!",
            "3, 3 2 1 Поехали!",
            "2, 2 1 Поехали!",
            "1, Поехали!"
    })
    void testAnotherOfBlastOff(int start, String expected) {
        assertEquals(expected, MyHomework.blastOff(start), "Обратный отсчёт от " + start + " неверен");
    }

    @Tag("SpecialTest")
    void testSumToN() {
        System.out.println("Тест. Сумма всех чисел до N!");
        int result = MyHomework.sumToN(5);
        int expected = 15; // 1+2+3+4+5 — сверьте с реальным поведением метода
        System.out.println("Ожидаемое значение: " + expected);
        System.out.println("Фактическое значение: " + result);

        assertEquals(expected, result, "Сумма чисел до 5 посчитана неверно");
    }

    @Tag("SpecialTest")
    void testHasBug() {
        System.out.println("Тест. Проверка на наличие слова 'BUG'!");
        String[] list = {"BUG", "DAY", "BUN", "FUN"};
        boolean expected = true; // BUG в списке есть — ищем его наличие
        boolean result = MyHomework.hasBug(list);
        System.out.println("Ожидаемое значение: " + expected);
        System.out.println("Фактическое значение: " + result);

        assertEquals(expected, result, "Метод не нашёл BUG в списке");
    }

    @Tag("SpecialTest")
    void testGetInRange() {
        System.out.println("Тест! Чётные числа внутри диапазона!");
        String result = MyHomework.getEventInRange(2, 5);
        String expected = "2 4"; // чётные в диапазоне 2..5 — сверьте с реальным поведением
        System.out.println("Ожидаемое значение: " + expected);
        System.out.println("Фактическое значение: " + result);

        assertEquals(expected, result, "Чётные числа в диапазоне 2..5 определены неверно");
    }

    @Tag("SpecialTest")
    void testFindMax() {
        System.out.println("Тест! Максимальное число в массиве!");
        int[] numbers = {5, 6, 22, 55, 111};
        int result = MyHomework.findMax(numbers);
        System.out.println("Ожидаемое значение: 111");
        System.out.println("Фактическое значение: " + result);

        assertEquals(111, result, "Максимум в массиве определён неверно");
    }

    @Tag("SpecialTest")
    void testReverse() {
        System.out.println("Тест! Обратный порядок в массиве!");
        String[] arr = {"One", "Two", "Zero"};
        String[] result = MyHomework.reverse(arr);
        String[] expected = {"Zero", "Two", "One"};
        System.out.println("Ожидаемое значение: " + Arrays.toString(expected));
        System.out.println("Фактическое значение: " + Arrays.toString(result));

        assertArrayEquals(expected, result, "Массив не развёрнут");
    }

    @Tag("SpecialTest")
    void testCalcAverage() {
        System.out.println("Тест! Среднее значение в массиве!");
        List<Integer> list = Arrays.asList(5, 6, 7, 5, 8, 3);
        int result = MyHomework.calcAverage(list); // среднее 5,67 — сверьте, что возвращает метод
        int expected = 6;
        System.out.println("Ожидаемое значение: " + expected);
        System.out.println("Фактическое значение: " + result);

        assertEquals(expected, result, "Среднее посчитано неверно");
    }

    @Tag("SpecialTest")
    void testRemoveSpecificName() {
        System.out.println("Тест! Исключение имени из списка!");
        List<String> list = Arrays.asList("РОЗА", "Мимоза", "Ромашка", "АСТРА");
        List<String> result = MyHomework.removeSpecificName(list, "РОЗА");
        List<String> expected = Arrays.asList("Мимоза", "Ромашка", "АСТРА");
        System.out.println("Ожидаемое значение: " + expected);
        System.out.println("Фактическое значение: " + result);

        assertEquals(expected, result, "Список после удаления не совпал");
    }
}