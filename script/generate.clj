(ns generate
  (:require [babashka.fs :as fs] 
            [clojure.string :as str]
            [util]))

(defn generate-solution
  [solution-template year day]
  (let [safe-year (str "y" year)
        safe-day (str "d" day)
        solution-filename (str safe-day ".clj")
        solution-path (fs/path "src" safe-year)
        full-path (fs/path solution-path solution-filename)]
    (if (fs/exists? full-path)
      (println "Solution for year" year "and day" day "already exists")
      (do
        (fs/create-dirs solution-path)
        (spit (str full-path)
              (-> (slurp solution-template)
                  (str/replace #"__YEAR__" (str year))
                  (str/replace #"__DAY__" (str day))))
        (println "Created template for year" year "and day" day "at" (str full-path))))))

