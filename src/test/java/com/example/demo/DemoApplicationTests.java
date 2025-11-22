package com.example.demo;

import com.example.demo.service.PrototypeBean;
import com.example.demo.service.SingletonBean;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.beans.factory.aot.AutowiredMethodArgumentsResolver;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.InstanceSupplier;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.annotation.ContextAnnotationAutowireCandidateResolver;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.core.test.tools.Compiled;
import org.springframework.core.test.tools.TestCompiler;

import java.util.function.BiConsumer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DemoApplicationTests {
    @Test
    void contextLoads() {
        assertThat(true).isTrue();
    }

    @Test
    @Disabled("instance supplier is not supported")
    void processAheadOfTimeWhenHasSingletonAndPrototypeBean() {
        RootBeanDefinition singletonDef = new RootBeanDefinition(SingletonBean.class);
        singletonDef.setInstanceSupplier(SingletonBean::new);

        RootBeanDefinition prototypeDef = new RootBeanDefinition(PrototypeBean.class);
        prototypeDef.setScope("prototype");

        InstanceSupplier<PrototypeBean> instanceSupplier =
                BeanInstanceSupplier.<PrototypeBean>forConstructor(String.class)
                        .withGenerator((registeredBean1, args1) ->
                                new PrototypeBean(args1.get(0)));

        instanceSupplier = instanceSupplier.andThen((registeredBean, instance) -> {
            AutowiredMethodArgumentsResolver.forRequiredMethod("setSingletonBean", SingletonBean.class)
                    .resolve(registeredBean, args -> instance.setSingletonBean(args.get(0)));

            return instance;
        });

        prototypeDef.setInstanceSupplier(instanceSupplier);

        GenericApplicationContext ctx = new GenericApplicationContext();
        DefaultListableBeanFactory var2 = ctx.getDefaultListableBeanFactory();
        var2.setAutowireCandidateResolver(new ContextAnnotationAutowireCandidateResolver());
        var2.setDependencyComparator(AnnotationAwareOrderComparator.INSTANCE);
        var2.registerBeanDefinition("singletonBean", singletonDef);
        var2.registerBeanDefinition("prototypeBean", prototypeDef);

        testCompiledResult(ctx, (initializer, compiled) -> {
            GenericApplicationContext freshApplicationContext = toFreshApplicationContext(initializer);
            assertThat(freshApplicationContext.getBean("singletonBean")).isInstanceOf(SingletonBean.class);
        });
    }

    /**
     * @see spring-framework test org.springframework.context.aot.ApplicationContextAotGeneratorTests
     * <p>
     * https://github.com/spring-projects/spring-framework/blob/main/spring-context/src/test/java/org/springframework/context/aot/ApplicationContextAotGeneratorTests.java
     */
    @Test
    void processAheadOfTimeWhenHasSingletonBean() {
        GenericApplicationContext applicationContext = new GenericApplicationContext();
        applicationContext.registerBeanDefinition("singletonBean", new RootBeanDefinition(SingletonBean.class));

        testCompiledResult(applicationContext, (initializer, compiled) -> {
            GenericApplicationContext freshApplicationContext = toFreshApplicationContext(initializer);
            assertThat(freshApplicationContext.getBeanDefinitionNames()).containsOnly("singletonBean");
            assertThat(freshApplicationContext.getBean("singletonBean")).isInstanceOf(SingletonBean.class);
        });
    }

    private static TestGenerationContext processAheadOfTime(GenericApplicationContext applicationContext) {
        ApplicationContextAotGenerator generator = new ApplicationContextAotGenerator();
        TestGenerationContext generationContext = new TestGenerationContext();
        generator.processAheadOfTime(applicationContext, generationContext);
        generationContext.writeGeneratedContent();

        return generationContext;
    }

    private static void testCompiledResult(
            GenericApplicationContext applicationContext,
            BiConsumer<ApplicationContextInitializer<GenericApplicationContext>, Compiled> result) {

        testCompiledResult(processAheadOfTime(applicationContext), result);
    }

    @SuppressWarnings("unchecked")
    private static void testCompiledResult(
            TestGenerationContext generationContext,
            BiConsumer<ApplicationContextInitializer<GenericApplicationContext>, Compiled> result) {

        TestCompiler.forSystem().with(generationContext).compile(compiled ->
                result.accept(compiled.getInstance(ApplicationContextInitializer.class), compiled));
    }

    private static GenericApplicationContext toFreshApplicationContext(
            ApplicationContextInitializer<GenericApplicationContext> initializer) {

        GenericApplicationContext freshApplicationContext = createFreshApplicationContext(initializer);
        freshApplicationContext.refresh();
        return freshApplicationContext;
    }

    private static GenericApplicationContext createFreshApplicationContext(
            ApplicationContextInitializer<GenericApplicationContext> initializer) {

        GenericApplicationContext freshApplicationContext = new GenericApplicationContext();
        initializer.initialize(freshApplicationContext);
        return freshApplicationContext;
    }
}
