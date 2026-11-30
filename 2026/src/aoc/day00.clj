(ns aoc.day00
  (:require
   [clojure.string :as str]))

(defn parse [input] (->> input
                         str/split-lines
                         (map parse-long)))

(defn part1 [input] (reduce + (parse input)))
(defn part2 [input] (reduce * (parse input)))