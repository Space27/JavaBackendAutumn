package edu.hw7;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class Task4Test {

    @Test
    @DisplayName("0 итераций в однопотоке")
    void calculatePi_shouldReturn0For0Iterations() {
        int iterations = 0;

        double result = Task4.calculatePi(iterations);

        assertThat(result)
            .isZero();
    }

    @Test
    @DisplayName("Постепенное увеличение итераций в однопотоке")
    void calculatePi_shouldReduceErrorWithIterationIncreasing() {
        double errorLow = Task4.countTheTimeAndErrorForSimplePiCalculation(1_000).error();
        double errorMid = Task4.countTheTimeAndErrorForSimplePiCalculation(100_000).error();
        double errorHigh = Task4.countTheTimeAndErrorForSimplePiCalculation(10_000_000).error();

        assertThat(errorLow).isLessThan(0.1);
        assertThat(errorMid).isLessThan(0.01);
        assertThat(errorHigh).isLessThan(0.002);
    }

    @Test
    @DisplayName("0 итераций в многопотоке")
    void calculatePiInParallel_shouldReturn0For0Iterations() {
        int iterations = 0;

        double result = Task4.calculatePiInParallel(iterations);

        assertThat(result)
            .isZero();
    }

    @Test
    @DisplayName("Постепенное увеличение итераций в многопотоке")
    void calculatePiInParallel_shouldReduceErrorWithIterationIncreasing() {
        double errorLow = Task4.countTheTimeAndErrorParallelPiCalculation(1_000).error();
        double errorMid = Task4.countTheTimeAndErrorParallelPiCalculation(100_000).error();
        double errorHigh = Task4.countTheTimeAndErrorParallelPiCalculation(10_000_000).error();

        assertThat(errorLow).isLessThan(0.1);
        assertThat(errorMid).isLessThan(0.01);
        assertThat(errorHigh).isLessThan(0.002);
    }
}
