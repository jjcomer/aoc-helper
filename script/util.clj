(ns util
  (:import [java.time ZonedDateTime ZoneId])
  (:require [babashka.cli :as cli]))

(def aoc-zone (ZoneId/of "America/New_York"))

(defn get-current-day
  "Returns the numeric value of the day in EST (America/New_York)"
  []
  (let [now (.toLocalDate (ZonedDateTime/now aoc-zone))]
    (.getDayOfMonth now)))

(defn get-current-year
  "Returns the current year in EST (America/New_York)"
  []
  (let [now (.toLocalDate (ZonedDateTime/now aoc-zone))]
    (.getYear now)))

(defn gen-solution-ns
  [year day]
  (symbol (str "y" year ".d" day)))

(defn show-help
  [spec]
  (cli/format-opts (merge spec {:order (vec (keys (:spec spec)))})))

(defn gen-spec [spec defaults]
  {:spec spec
   :exec-args defaults
   :error-fn (fn [{:keys [spec type cause msg option] :as data}]
               (if (= :org.babashka/cli type)
                 (case cause
                   :require
                   (println
                    (format "Missing required argument:\n%s\n\n%s"
                            (cli/format-opts {:spec (select-keys spec [option])})
                            (show-help {:spec spec})))
                   (println (format "%s\n\n%s" msg (show-help {:spec spec}))))
                 (throw (ex-info msg data)))
               (System/exit 1))})

(def general-input-spec
  (gen-spec {:year {:alias :y
                    :coerce :long
                    :desc "The year this input is associated with. Defaults to current year"
                    :validate #(<= 2015 %)}
             :day {:alias :d
                   :coerce :long
                   :desc "The day this input is associated with. Defaults to the current day"
                   :validate #(<= 1 % 25)}
             :help {:alias :h}}
            {:day (get-current-day)
             :year (get-current-year)}))

(defmacro time-execution
  "Evaluates expr, returning {:return <result> :time <elapsed description>}.
  Output printed by expr is left alone so debug printing works as expected."
  [expr]
  `(let [start# (System/nanoTime)
         ret# ~expr]
     {:return ret#
      :time   (format "Elapsed time: %.3f msecs"
                      (/ (- (System/nanoTime) start#) 1e6))}))
