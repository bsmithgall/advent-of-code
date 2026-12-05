(ns aoc.day04
  (:require
   [clojure.test :refer [deftest is]]
   [clojure.string :as str]))

(defn printable? [slot]
  (<= (count (set (remove #{\?} slot))) 1))

(defn fits? [line instruction-ct]
  (every?
   (fn [ct] (printable? (take-nth instruction-ct (drop ct line))))
   (range instruction-ct)))

(defn find-group-size [line]
  (first (for [i (range 1 (inc (count line)))
               :when (fits? line i)]
           i)))

(defn part1 [input]
  (->>
   input
   str/split-lines
   (map find-group-size)
   (reduce +)))

(defn part2 [input]
  (find-group-size (str/replace input #"\s" "")))

(deftest part1-test
  (is (= 16 (part1 "rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???
"))))

(deftest part2-test
  (is (= 16 (part2 "rro??
?g
?g???
??r?????
??g?
??
yy?v?o
???v
b?g??
?y??v?or
????r?o
??
?????
?r??v?r
"))))