import glob
import os
import numpy as np
import subprocess
import time
import gymnasium as gym
from Env import SpaceInvaderEnv
from stable_baselines3 import DQN,PPO
from stable_baselines3.common.vec_env import DummyVecEnv, VecNormalize
from stable_baselines3.common.monitor import Monitor
from Callback import TrainAndLoggingCallback



proc = subprocess.Popen(
    ["mvn","clean","compile","javafx:run"],
    stdout=subprocess.DEVNULL,
    stderr=subprocess.DEVNULL
)
time.sleep(5)
LOG_DIR= f'logs'
MODEL_DIR= f'train'
STATS_PATH = os.path.join(MODEL_DIR, 'vec_normalize.pkl')
callback = TrainAndLoggingCallback(check_freq=50_000, save_path=MODEL_DIR)

#latest model
model_files = glob.glob(os.path.join(MODEL_DIR, "*.zip"))
if model_files and os.path.exists(STATS_PATH):
    latest = max(model_files, key=os.path.getctime)
    print('load model'+ latest)
    vec_env = DummyVecEnv([lambda: Monitor(SpaceInvaderEnv())])
    env = VecNormalize.load(STATS_PATH, venv=vec_env)
    env.training = True
    model = PPO.load(latest, env=env,device='cuda',tensorboard_log='logs')
    model.ent_coef = 0.001
    model.policy.optimizer.param_groups[0]['lr'] = 1e-5
    reset_timesteps = False
else:
    vec_env = DummyVecEnv([lambda: Monitor(SpaceInvaderEnv())])
    env = VecNormalize(vec_env, norm_obs=True, norm_reward=True, gamma=0.99)
    env.save(STATS_PATH)
    print('new model')
    model = PPO("MultiInputPolicy", env, verbose=1, tensorboard_log='logs', 
                learning_rate=3e-4,ent_coef=0.01, n_steps=2048, batch_size=32, n_epochs=10, device="cuda")

model.learn(total_timesteps=100_000_000,callback=callback)
env.close()
proc.terminate()










# model = PPO.load('train/best_model_1967000.zip')

# for i in range(10):
#     obs= env.reset()
#     done = False
#     while not done:
#         action,_ = model.predict(obs)
#         obs, reward, done, info = env.step(action)
#         print(obs,reward)