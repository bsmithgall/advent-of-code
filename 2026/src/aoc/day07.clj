(ns aoc.day07
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is]]))

(defn parse-line [line]
  (condp re-matches line
    #"(\w+) is at (-?\d+),(-?\d+)"
    :>> (fn [[_ name x y]]
          [name [:at [(parse-long x) (parse-long y)]]])
    #"(\w+) is between (\w+) and (\w+)"
    :>> (fn [[_ name a b]]
          [name [:between a b]])
    #"(\w+) is ([+-]\d+),([+-]\d+) from (\w+)"
    :>> (fn [[_ name delta-x delta-y ref]]
          [name [:from [(parse-long delta-x) (parse-long delta-y)] ref]])))

(defn parse [input]
  (->> input
       str/trimr
       str/split-lines
       (map parse-line)))

(defn midpoint [[x1 y1] [x2 y2]]
  [(/ (+ x1 x2) 2)
   (/ (+ y1 y2) 2)])

(def locate
  (memoize
   (fn [rules name]
     (let [[tag :as rule] (rules name)]
       (case tag
         :at (let [[_ coords] rule] coords)
         :between (let [[_ a b] rule] (midpoint (locate rules a) (locate rules b)))
         :from (let [[_ coord ref] rule] (mapv + coord (locate rules ref))))))))

(defn part1 [input] (locate (into {} (parse input)) "SHOVEL"))

;; got major llm assist on this part
(defn to-equation [axis [subj [tag :as rule]]]
  (case tag
    :at (let [[_ coords] rule] {:coeffs {subj 1} :const (nth coords axis)})
    :between (let [[_ a b] rule] {:coeffs {subj 2, a -1, b -1} :const 0})
    :from (let [[_ coords ref] rule] {:coeffs {subj 1, ref -1} :const (nth coords axis)})))

(defn scale [equation k]
  {:coeffs (update-vals (:coeffs equation) #(* k %))
   :const (* k (:const equation))})

(defn add [e1 e2]
  (let [merged (merge-with + (:coeffs e1) (:coeffs e2))
        without-zeroes (remove (comp zero? val) merged)]
    {:coeffs (into {} without-zeroes)
     :const (+ (:const e1) (:const e2))}))

(defn eliminate-coeff [equation subj pivot]
  (let [c (get-in equation [:coeffs subj] 0)]
    (add equation (scale pivot (- c)))))

(defn normalize [equation coeff]
  (scale equation (/ 1 (get-in equation [:coeffs coeff]))))

(defn eliminate-pivots [pivots equation]
  (reduce (fn [eq subj]
            (if-let [pivot (pivots subj)] (eliminate-coeff eq subj pivot) eq))
          equation
          (keys (:coeffs equation))))

(defn add-pivot [pivots equation]
  (let [v (first (keys (:coeffs equation)))
        normalized (normalize equation v)
        eliminated (update-vals pivots #(eliminate-coeff % v normalized))]
    (assoc eliminated v normalized)))

(defn add-equation [pivots equation]
  (let [reduced (eliminate-pivots pivots equation)]
    (if (empty? (:coeffs reduced))
      pivots
      (add-pivot pivots reduced))))

(defn part2 [input]
  (let [rules (parse input)
        x-axis (reduce add-equation {} (map #(to-equation 0 %) rules))
        y-axis (reduce add-equation {} (map #(to-equation 1 %) rules))]
    [(get-in x-axis ["X", :const]) (get-in y-axis ["X", :const])]))

(def sample "A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B")

(deftest part1-test
  (is (= [10185, 13797] (part1 sample))))