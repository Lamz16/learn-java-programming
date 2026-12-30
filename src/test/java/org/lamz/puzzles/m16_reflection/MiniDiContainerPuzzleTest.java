package org.lamz.puzzles.m16_reflection;

import org.junit.jupiter.api.Test;
import org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzle.MiniApplicationContext;
import org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzle.MiniComponent;
import org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzle.MiniInject;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MiniDiContainerPuzzleTest {

    @MiniComponent
    public static class UserRepo {
        public String findName() {
            return "Andika";
        }
    }

    @MiniComponent
    public static class GreetingService {
        private final UserRepo userRepo;

        public GreetingService(UserRepo userRepo) {
            this.userRepo = userRepo;
        }

        public String greet() {
            return "Halo, " + userRepo.findName();
        }
    }

    @MiniComponent
    public static class FieldInjectedController {
        @MiniInject
        private GreetingService greetingService;

        public String handle() {
            return greetingService.greet();
        }
    }

    @MiniComponent
    public static class CycleA {
        public CycleA(CycleB b) {
        }
    }

    @MiniComponent
    public static class CycleB {
        public CycleB(CycleA a) {
        }
    }

    public static class NotAComponent {
    }

    public interface Calculator {
        int add(int a, int b);
    }

    @Test
    void shouldResolveSingletonBeansWithConstructorAndFieldInjection() {
        var ctx = new MiniApplicationContext();

        var repo1 = ctx.getBean(UserRepo.class);
        var repo2 = ctx.getBean(UserRepo.class);
        assertSame(repo1, repo2);

        var service = ctx.getBean(GreetingService.class);
        assertEquals("Halo, Andika", service.greet());

        var controller = ctx.getBean(FieldInjectedController.class);
        assertEquals("Halo, Andika", controller.handle());
    }

    @Test
    void shouldRejectNonComponentAndDetectCircularDependency() {
        var ctx = new MiniApplicationContext();
        assertThrows(IllegalArgumentException.class, () -> ctx.getBean(NotAComponent.class));
        assertThrows(IllegalStateException.class, () -> ctx.getBean(CycleA.class));
    }

    @Test
    void shouldCountCallsViaDynamicProxy() {
        var counter = new AtomicInteger(0);
        Calculator proxy = MiniDiContainerPuzzle.wrapWithCallCounter(
            Calculator.class,
            Integer::sum,
            counter
        );

        assertEquals(7, proxy.add(3, 4));
        assertEquals(10, proxy.add(2, 8));
        assertEquals(2, counter.get());
    }
}
