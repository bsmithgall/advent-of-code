(ns aoc.day02
  (:require
   [clojure.test :refer [deftest is]]
   [clojure.string :as str]))

(defn path [input]
  (partition 2 1 (str "r" (str/trim input))))

(def waypoint (zipmap "roygbv" (range)))
(defn dist [from to]
  (-> (waypoint to)
      (- (waypoint from) 1) ; offset to force wraparounds
      (mod (count waypoint))
      inc))

(defn part1 [input]
  (reduce +
          (map
           (fn [[from to]] (dist from to))
           (path input))))

(def travel-path (zipmap "rvbgyo" (range)))
(defn part2 [input]
  (->> input
       str/trim
       (sort-by travel-path)
       (apply str)
       part1))

(deftest part1-test
  (is (= 11 (part1 "roygbv")))
  (is (= 30 (part1 "vbgyor")))
  (is (= 35 (part1 "vvvvvv"))))

(deftest part2-test
  (is (= 33 (part2 "vrvbvg")))
  (is (= 55 (part2 "groovyyoyo")))
  (is (= 103 (part2 "roygbvroygbvroygbv"))))