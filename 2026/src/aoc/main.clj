(ns aoc.main
  (:require
   [aoc.util :as util]))

(defn resolve-part
  "Returns the var for e.g. aoc.day00/part1, or nil if it doesn't exist."
  [day part]
  (->
   (format "aoc.day%02d/%s" day part)
   symbol
   requiring-resolve))

(defn evaluate
  "Calls (f input) and returns {:result <value> :ms <elapsed millis>}."
  [f input]
  (let [start (System/nanoTime)
        result (f input)
        ms (/ (- (System/nanoTime) start) 1e6)]
    {:result result :ms ms}))

(defn run-day [day]
  (let [input (util/input day)]
    (doseq [part ["part1", "part2"]]
      (when-let [f (resolve-part day part)]
        (let [{:keys [result ms]} (evaluate f input)]
          (printf "%s: %s (%.2fms)%n" part result ms))))))

(defn -main [& args]
  (run-day (parse-long (first args))))
