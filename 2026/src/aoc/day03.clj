(ns aoc.day03
  (:require
   [aoc.grid :as grid]
   [clojure.test :refer [deftest is]]))

(defn part1 [input]
  (let [grid (grid/parse-grid input)
        trees (grid/coords-of grid \#)]
    (count (for [[r c] trees
                 k (range 1 (- (:h grid) (max r c)))
                 :when (every? trees
                               [[r (+ c k)],
                                [(+ r k) c],
                                [(+ r k) (+ c k)]])]
             1))))

(defn part2 [input]
  (let [grid (grid/parse-grid input)
        trees (grid/coords-of grid \#)]
    (count (for [[r c] trees
                 [r2 c2] trees
                 :let [dr (- r2 r)
                       dc (- c2 c)]
                 :when (and (>= dc 1) (>= dr 0))
                 :when (every? trees [[(+ r dr dc) (- (+ c dc) dr)]
                                      [(+ r dc) (- c dr)]])]
             1))))

(deftest part1-test
  (is (= 5 (part1 "#.#.#
.....
#.#.#
.....
#.#.#
")))
  (is (= 30 (part1 "#####
#####
#####
#####
#####
"))))

(deftest part2-test
  (is (= 6 (part2 "..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
")))
  (is (= 196 (part2 "#######
#######
#######
#######
#######
#######
#######
"))))