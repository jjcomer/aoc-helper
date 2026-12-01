(ns aoc
  (:require [runner]
            [generate]
            [api]
            [util]
            [clojure.string :as str]
            [babashka.cli :as cli]))

(defn- run-with-opts
  "Parses args with spec, printing help when requested, otherwise calls f with the parsed opts"
  [spec args f]
  (let [{:keys [help] :as opts} (cli/parse-opts args spec)]
    (if help
      (println (util/show-help spec))
      (f opts))))

(defn solve-task [input-dir auth-file args]
  (run-with-opts util/general-input-spec args
                 (fn [{:keys [year day]}] (runner/run-solution auth-file input-dir year day))))

(defn run-tests-task [args]
  (run-with-opts util/general-input-spec args
                 (fn [{:keys [year day]}] (runner/run-tests year day))))

(defn gen-new-task [solution-template args]
  (run-with-opts util/general-input-spec args
                 (fn [{:keys [year day]}] (generate/generate-solution solution-template year day))))

(defn get-input-task [auth-file input-dir args]
  (run-with-opts util/general-input-spec args
                 (fn [{:keys [year day]}] (api/download-input auth-file input-dir year day))))

(def store-auth-spec
  (util/gen-spec {:session {:alias :s
                            :validate #(not (str/blank? %))
                            :desc "Session key from browser cookie"
                            :require true}
                  :year {:desc "The year this session key is associated with. If not provided will default to current year"
                         :coerce :long
                         :alias :y}
                  :help {:coerce :boolean
                         :desc "Print out task help"}}
                 {:year (util/get-current-year)}))

(defn store-auth-task [auth-file args]
  (run-with-opts store-auth-spec args
                 (fn [{:keys [year session]}] (api/store-auth auth-file year session))))
