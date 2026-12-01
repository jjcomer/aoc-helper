(ns runner
  (:require [clojure.test :as test]
            [babashka.fs :as fs]
            [bling.core :as bling]
            [util]
            [api]))

(defn get-input
  [auth-file input-dir year day]
  (let [input-path (fs/path input-dir (str year) (str day ".txt"))]
    (when-not (fs/exists? input-path)
      (api/download-input auth-file input-dir year day))
    (if (fs/exists? input-path)
      (slurp (str input-path))
      (throw (ex-info "Missing Input" {:day day :year year})))))

(defn- resolve-solution-fn
  [solution-ns fn-name]
  (or (ns-resolve solution-ns fn-name)
      (throw (ex-info (format "Solution namespace %s is missing the `%s` fn" solution-ns fn-name)
                      {:ns solution-ns :fn fn-name}))))

(defn run-solution
  [auth-file input-dir year day]
  (let [input (get-input auth-file input-dir year day)
        solution-ns (util/gen-solution-ns year day)
        _ (require solution-ns)
        generator-fn (resolve-solution-fn solution-ns 'generator)
        part1-fn (resolve-solution-fn solution-ns 'solve-part-1)
        part2-fn (resolve-solution-fn solution-ns 'solve-part-2)
        generator (util/time-execution (generator-fn input))
        parsed-input (:return generator)]
    (bling/callout {:type :info
                    :label "Input Generation"}
                   (:time generator))
    (let [{:keys [return time]} (util/time-execution (part1-fn parsed-input))]
      (bling/callout {:type :positive
                      :label "Part 1 Solution"}
                     (format "Result: %s\n%s" return time)))

    (let [{:keys [return time]} (util/time-execution (part2-fn parsed-input))]
      (bling/callout {:type :positive
                      :label "Part 2 Solution"}
                     (format "Result: %s\n%s" return time)))))

(defn run-tests
  [year day]
  (let [test-ns (util/gen-solution-ns year day)
        _ (require test-ns)
        {:keys [fail error]} (test/run-tests test-ns)]
    ;; Exit non-zero so scripts and CI notice failures
    (when (pos? (+ fail error))
      (System/exit 1))))
