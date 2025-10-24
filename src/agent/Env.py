


import time
import gymnasium as gym
from gymnasium import Env
from gymnasium import spaces
import numpy as np
import random
from py4j.java_gateway import JavaGateway, GatewayParameters


class SpaceInvaderEnv(gym.Env):
    def __init__(self):
        super(SpaceInvaderEnv, self).__init__()

        self.gateway = JavaGateway(gateway_parameters=GatewayParameters(port=25333))
        try:
            self.game_java = self.gateway.entry_point
        finally:
            self.gateway.close()
        print("env init")

        self.observation_space = spaces.Dict(
            {
                "Player":spaces.Box(low=0, high=800, shape=(3,), dtype=np.float64),
                "Boss":spaces.Box(low=0, high=800, shape=(3,), dtype=np.float64),
                "Star":spaces.Box(low=0, high=800, shape=(2,), dtype=np.float64),



                "Enemies":spaces.Box(low=0, high=800, shape=(10,), dtype=np.float64),
                "Moon":spaces.Box(low=0, high=800, shape=(20,), dtype=np.float64),
                "Ebullets":spaces.Box(low=0, high=800, shape=(10,), dtype=np.float64),
            }
        )

        #[0: stay, 1: move left, 2: move right, 3: shoot]
        self.action_space = spaces.Discrete(4)

    def get_obs(self):
        
        obs = {
                "Player":np.array([self.game_java.getPlayer().getX(),self.game_java.getPlayer().getY(),self.game_java.getPlayer().getHealth()]),
                "Boss": np.array(self.game_java.getBoss()),
                "Star": np.array(self.game_java.getUp()),


                "Enemies": np.array(self.game_java.getEnemies() ),
                "Moon": np.array(self.game_java.getMoon()),
                "Ebullets": np.array(self.game_java.geteBullets()),
            }
        
        return obs

    def step(self, action):
        self.game_java.Action(int(action))


        # Compute reward

        # Check done
        done = bool(self.game_java.getGameOver())
        info = {}

        return self.get_obs(), self.get_reward(), done, False, info

    def reset(self, seed = None, options = None):
        """Reset the Java game and return initial state."""
        super().reset(seed=seed)
        self.game_java.startGame()
        self.state = self.get_obs()
        return self.state, {}

    def close(self):
        self.gateway.close() 
    def get_reward(self):
        self.reward = self.game_java.getReward()
        return self.reward
        
