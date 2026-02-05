import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const Dashboard = () => {
    const [tasks, setTasks] = useState([]);
    const [title, setTitle] = useState('');
    const [description, setDescription] = useState('');
    const [message, setMessage] = useState('');
    const navigate = useNavigate();

    const fetchTasks = async () => {
        try {
            const response = await api.get('/tasks');
            setTasks(response.data);
        } catch (err) {
            console.error(err);
            if (err.response && err.response.status === 403) {
                // handle token expiry or clean logout
                handleLogout();
            }
        }
    };

    useEffect(() => {
        fetchTasks();
    }, []);

    const handleCreateTask = async (e) => {
        e.preventDefault();
        try {
            await api.post('/tasks', { title, description });
            setTitle('');
            setDescription('');
            setMessage('Task created successfully');
            fetchTasks();
        } catch (err) {
            setMessage('Failed to create task');
        }
    };

    const handleDeleteTask = async (id) => {
        try {
            await api.delete(`/tasks/${id}`);
            fetchTasks();
        } catch (err) {
            setMessage('Failed to delete task');
        }
    };

    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/login');
    };

    return (
        <div className="container">
            <header className="header">
                <h2>Task Dashboard</h2>
                <button onClick={handleLogout} className="logout-btn">Logout</button>
            </header>

            {message && <p className="message">{message}</p>}

            <div className="task-form">
                <h3>Add New Task</h3>
                <form onSubmit={handleCreateTask}>
                    <input
                        type="text"
                        placeholder="Title"
                        value={title}
                        onChange={(e) => setTitle(e.target.value)}
                        required
                    />
                    <textarea
                        placeholder="Description"
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                    ></textarea>
                    <button type="submit">Add Task</button>
                </form>
            </div>

            <div className="task-list">
                <h3>Your Tasks</h3>
                {tasks.length === 0 ? <p>No tasks found.</p> : (
                    <ul>
                        {tasks.map(task => (
                            <li key={task.id} className="task-item">
                                <div>
                                    <h4>{task.title}</h4>
                                    <p>{task.description}</p>
                                    <small>Created at: {new Date(task.createdAt).toLocaleString()}</small>
                                </div>
                                <button onClick={() => handleDeleteTask(task.id)} className="delete-btn">Delete</button>
                            </li>
                        ))}
                    </ul>
                )}
            </div>
        </div>
    );
};

export default Dashboard;
