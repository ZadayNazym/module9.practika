import java.util.*;

// =======================
// ====== FACADE =========
// =======================

// Подсистемы

class RoomBookingSystem {
    public void bookRoom(String name) {
        System.out.println("Номер забронирован для: " + name);
    }

    public void cancelBooking(String name) {
        System.out.println("Бронирование отменено для: " + name);
    }
}

class RestaurantSystem {
    public void reserveTable(String name) {
        System.out.println("Столик забронирован для: " + name);
    }

    public void orderFood(String food) {
        System.out.println("Заказана еда: " + food);
    }
}

class EventManagementSystem {
    public void organizeEvent(String event) {
        System.out.println("Мероприятие организовано: " + event);
    }
}

class CleaningService {
    public void scheduleCleaning(String room) {
        System.out.println("Уборка запланирована для: " + room);
    }

    public void cleanNow(String room) {
        System.out.println("Уборка выполнена для: " + room);
    }
}

class TaxiService {
    public void callTaxi(String name) {
        System.out.println("Такси вызвано для: " + name);
    }
}

// Фасад

class HotelFacade {
    private RoomBookingSystem room = new RoomBookingSystem();
    private RestaurantSystem restaurant = new RestaurantSystem();
    private EventManagementSystem event = new EventManagementSystem();
    private CleaningService cleaning = new CleaningService();
    private TaxiService taxi = new TaxiService();

    // Бронирование номера + услуги
    public void bookFullService(String name) {
        System.out.println("\n=== Полный сервис ===");
        room.bookRoom(name);
        restaurant.orderFood("Завтрак");
        cleaning.scheduleCleaning("Номер " + name);
    }

    // Организация мероприятия
    public void organizeEvent(String name) {
        System.out.println("\n=== Организация мероприятия ===");
        event.organizeEvent(name);
        room.bookRoom("Участники");
    }

    // Ресторан + такси
    public void restaurantWithTaxi(String name) {
        System.out.println("\n=== Ресторан + такси ===");
        restaurant.reserveTable(name);
        taxi.callTaxi(name);
    }

    // Дополнительно
    public void cancelRoom(String name) {
        room.cancelBooking(name);
    }

    public void requestCleaning(String roomName) {
        cleaning.cleanNow(roomName);
    }
}

// =======================
// ===== COMPOSITE =======
// =======================

abstract class OrganizationComponent {
    String name;

    public OrganizationComponent(String name) {
        this.name = name;
    }

    public void add(OrganizationComponent c) {}
    public void remove(OrganizationComponent c) {}

    public abstract void show(String indent);
    public abstract double getBudget();
    public abstract int getEmployeeCount();
}

// Сотрудник

class Employee extends OrganizationComponent {
    String position;
    double salary;

    public Employee(String name, String position, double salary) {
        super(name);
        this.position = position;
        this.salary = salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    @Override
    public void show(String indent) {
        System.out.println(indent + name + " (" + position + ") $" + salary);
    }

    @Override
    public double getBudget() {
        return salary;
    }

    @Override
    public int getEmployeeCount() {
        return 1;
    }
}

// Контрактор (не входит в бюджет)

class Contractor extends OrganizationComponent {
    double payment;

    public Contractor(String name, double payment) {
        super(name);
        this.payment = payment;
    }

    @Override
    public void show(String indent) {
        System.out.println(indent + name + " (Contractor) $" + payment);
    }

    @Override
    public double getBudget() {
        return 0; // не учитывается
    }

    @Override
    public int getEmployeeCount() {
        return 1;
    }
}

// Отдел

class Department extends OrganizationComponent {
    List<OrganizationComponent> list = new ArrayList<>();

    public Department(String name) {
        super(name);
    }

    @Override
    public void add(OrganizationComponent c) {
        list.add(c);
    }

    @Override
    public void remove(OrganizationComponent c) {
        list.remove(c);
    }

    @Override
    public void show(String indent) {
        System.out.println(indent + "[Отдел] " + name);
        for (OrganizationComponent c : list) {
            c.show(indent + "  ");
        }
    }

    @Override
    public double getBudget() {
        double sum = 0;
        for (OrganizationComponent c : list) {
            sum += c.getBudget();
        }
        return sum;
    }

    @Override
    public int getEmployeeCount() {
        int count = 0;
        for (OrganizationComponent c : list) {
            count += c.getEmployeeCount();
        }
        return count;
    }

    // Поиск сотрудника
    public void findEmployee(String name) {
        for (OrganizationComponent c : list) {
            if (c.name.equals(name)) {
                c.show("");
            }
            if (c instanceof Department) {
                ((Department) c).findEmployee(name);
            }
        }
    }

    // Список всех сотрудников
    public void listAllEmployees() {
        for (OrganizationComponent c : list) {
            if (c instanceof Employee || c instanceof Contractor) {
                c.show("");
            }
            if (c instanceof Department) {
                ((Department) c).listAllEmployees();
            }
        }
    }
}

// =======================
// ===== MAIN ============
// =======================

public class Main {
    public static void main(String[] args) {

        // ===== FACADE =====
        HotelFacade hotel = new HotelFacade();

        hotel.bookFullService("Али");
        hotel.organizeEvent("Конференция");
        hotel.restaurantWithTaxi("Бек");

        hotel.cancelRoom("Али");
        hotel.requestCleaning("101");

        // ===== COMPOSITE =====
        System.out.println("\n=== ОРГАНИЗАЦИЯ ===");

        Department company = new Department("Компания");

        Employee e1 = new Employee("Иван", "Менеджер", 1000);
        Employee e2 = new Employee("Анна", "Разработчик", 1500);
        Contractor c1 = new Contractor("Тимур", 500);

        Department it = new Department("IT");
        Department hr = new Department("HR");

        it.add(e2);
        it.add(c1);

        hr.add(e1);

        company.add(it);
        company.add(hr);

        company.show("");

        System.out.println("\nБюджет: " + company.getBudget());
        System.out.println("Сотрудников: " + company.getEmployeeCount());

        // Изменение зарплаты
        e1.setSalary(1200);

        System.out.println("\nНовый бюджет: " + company.getBudget());

        // Поиск
        System.out.println("\nПоиск сотрудника:");
        company.findEmployee("Анна");

        // Список
        System.out.println("\nВсе сотрудники:");
        company.listAllEmployees();
    }
}
