(ns aoc.day00
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is]]))

(defn parse [input] (->> input
                         str/split-lines
                         (map parse-long)))

(defn part1 [input] (reduce + (parse input)))
(defn part2 [input] (reduce * (parse input)))

(def sample "2\n4\n6")

(deftest part1-test
  (is (= 12 (part1 sample))))

(deftest part2-test
  (is (= 48 (part2 sample))))
