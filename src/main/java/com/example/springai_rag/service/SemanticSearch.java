package com.example.springai_rag.service;

import com.edduarte.similarity.Similarity;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.*;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SemanticSearch {

  /**
   * Returns the top N strings most similar to the query.
   *
   * @param query the search query
   * @param candidates list of text documents or strings
   * @param topN number of results to retrieve
   */
	@Async
  public CompletableFuture<List<String>> topNSimilar(
      String query,
      List<String> candidates,
      int topN
  ) {
    // Configure Jaccard with shingle length 5 for medium text
    var jaccard = Similarity.jaccard()
                             .withShingleLength(8);

    System.out.println("[SemanticSearch] inside topNSimilar()");
    // Compute similarity for each candidate in parallel
    List<Pair> scored = candidates.stream()
      .map(text -> new Pair(
          text,
          jaccard.of(query, text)
      ))
      .collect(Collectors.toList());

    // Sort by score descending and pick top N
    return CompletableFuture.completedFuture(scored.stream()
      .sorted(Comparator.comparingDouble(Pair::getScore).reversed())
      .limit(topN)
      .map(Pair::getText)
      .collect(Collectors.toList()));
  }

	@Async
	public CompletableFuture<List<String>> topNSimilar_2(
	    String query,
	    List<String> candidates,
	    int topN
	) {
	    return CompletableFuture.supplyAsync(() -> {
	        // Configure Jaccard with shingle length 8
	        var jaccard = Similarity.jaccard().withShingleLength(8);

	        System.out.println("[SemanticSearch] inside topNSimilar()");

	        // Compute similarity for each candidate
	        List<Pair> scored = candidates.stream()
	            .map(text -> new Pair(text, jaccard.of(query, text)))
	            .collect(Collectors.toList());

	        // Sort and return top N
	        return scored.stream()
	            .sorted(Comparator.comparingDouble(Pair::getScore).reversed())
	            .limit(topN)
	            .map(Pair::getText)
	            .collect(Collectors.toList());
	    });
	}
	
  // Helper to hold text and its similarity score
  private static class Pair {
    private final String text;
    private final double score;

    public Pair(String text, double score) {
      this.text = text;
      this.score = score;
    }
    public String getText() { return text; }
    public double getScore() { return score; }
  }

}

