(ns api
  (:require [clojure.edn :as edn]
            [babashka.fs :as fs]
            [babashka.http-client :as http]))

(def user-agent "github.com/jjcomer/aoc-helper")

(defn read-auth
  [auth-file]
  (if (fs/exists? auth-file)
    (-> auth-file slurp edn/read-string)
    {}))

(defn store-auth
  [auth-file year session-key]
  (spit auth-file (pr-str (assoc (read-auth auth-file) year session-key)))
  ;; The auth file holds credentials, so keep it readable by the owner only
  (when-not (fs/windows?)
    (fs/set-posix-file-permissions auth-file "rw-------")))

(defn fetch-auth
  [auth-file year]
  (get (read-auth auth-file) year))

(defn- fetch-error-message
  [{:keys [status]} year day]
  (case (long status)
    ;; AoC answers a missing session with 400 and an invalid/expired one with 500
    (400 500) (str "AoC rejected the session for " year " (HTTP " status "). It may have expired; "
                   "store a fresh one with `bb auth :year " year " :session <SESSION>`")
    404 (str "Input for year " year " day " day " is not available yet")
    (str "Unexpected response from AoC (HTTP " status ")")))

(defn download-input
  [auth-file input-dir year day]
  (if-let [session (fetch-auth auth-file year)]
    (let [base-path (fs/path input-dir (str year))
          input-path (fs/path base-path (str day ".txt"))]
      (if (fs/exists? input-path)
        (println "Input for year" year "and day" day "has already been fetched")
        (let [url (format "https://adventofcode.com/%s/day/%s/input" year day)
              _ (println "Fetching:" url)
              response (http/get url {:headers {"Cookie" (str "session=" session)
                                                "User-Agent" user-agent}
                                      :throw false})]
          (if (= 200 (:status response))
            (do
              (fs/create-dirs base-path)
              (spit (str input-path) (:body response))
              (println "Input for year" year "and day" day "successfully pulled"))
            (println (fetch-error-message response year day))))))
    (println "Missing auth for year:" year)))
