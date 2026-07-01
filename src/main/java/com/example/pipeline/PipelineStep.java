package com.example.pipeline;

/**
 * One unit of sequential work. Output of step N becomes input of step N+1.
 *
 * @param <I> input type
 * @param <O> output type
 */
public interface PipelineStep<I, O> {
    O execute(I input) throws Exception;
    String name();
    double progressWeight(); // fraction of total progress (all steps must sum to 1.0)
}
