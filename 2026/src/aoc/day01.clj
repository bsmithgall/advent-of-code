(ns aoc.day01
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is]]))

(defn top-3 [coll cmp]
  (->>
   coll
   frequencies
   (sort-by val cmp)
   (take 3)
   keys))

(defn parse [input] (->> input str/split-lines (map parse-long)))

(defn part1 [input] (reduce * (top-3 (parse input) >)))
(defn part2 [input] (reduce * (top-3 (parse input) <)))

(def sample "57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
")

(deftest part1-test
  (is (= 186276 (part1 sample))))

(deftest part2-test
  (is (= 193050 (part2 sample))))
