(ns aoc.day08
  (:require
   [clojure.test :refer [deftest is]]
   [clojure.string :as str]))

(defn parse [input]
  (let [[_ seed start len]
        (re-matches #"Seed: (\w+)\sPassword start: (\d+)\sPassword length: (\d+)\s?" input)]
    [seed (parse-long start) (parse-long len)]))

(defn extend-seed [seed n]
  (str seed (str/reverse (subs seed (dec n) (+ n (dec n))))))

(defn part1 [input]
  (let [[start-seed start len] (parse input)]
    (loop [seed start-seed n 1]
      (if (> (+ start len) (count seed))
        (recur (extend-seed seed n) (inc n))
        (subs seed (dec start) (dec (+ start len)))))))

(defn find-block [start-seed-len char-idx]
  (loop [block-start start-seed-len n 1]
    (if (< char-idx (+ block-start n))
      [n (- char-idx block-start)]
      (recur (+ block-start n) (inc n)))))

(defn char-at [seed idx]
  (loop [idx idx]
    (if (< idx (count seed))
      (get seed idx)
      (let [[block offset] (find-block (count seed) idx)
            block-position (- (* 2 block) 2 offset)]
        (recur block-position)))))

(defn part2 [input]
  (let [[start-seed start len] (parse input)
        buffer 100000000000000
        chars (range (dec (+ buffer start)) (dec (+ buffer start len)))]
    (str/join (map #(char-at start-seed %) chars))))


(def sample "Seed: abcde
Password start: 60
Password length: 8
")

(deftest part1-test
  (is (= "dceacbed" (part1 sample))))

(deftest part2-test
  (is (= "edebcaac" (part2 sample))))
