(ns aoc.day00-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day00 :as day]))

(def sample "2\n4\n6")

(deftest part1-test
  (is (= 12 (day/part1 sample))))

(deftest part2-test
  (is (= 48 (day/part2 sample))))