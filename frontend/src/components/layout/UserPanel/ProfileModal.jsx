import React, { useState } from "react";
import useAuth from "../../../hooks/useAuth";
import Modal from "../../Modal/Modal";
import "./ProfileModal.css";

function ProfileModal({ onClose }) {
  const { user, updateProfile } = useAuth();
  const [formData, setFormData] = useState({
    username: user?.username || "",
    description: user?.description || "",
    avatar: user?.avatar || "",
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        setFormData((prev) => ({ ...prev, avatar: reader.result }));
      };
      reader.readAsDataURL(file);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    updateProfile(formData);
    onClose();
  };

  return (
    <Modal isOpen={true} title="Edit Profile" onClose={onClose}>
      <div className="profile-modal">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="avatar">Profile Picture</label>
            <input
              type="file"
              id="avatar"
              accept="image/*"
              onChange={handleFileChange}
            />
            {formData.avatar && (
              <img src={formData.avatar} alt="Preview" className="avatar-preview" />
            )}
          </div>
          <div className="form-group">
            <label htmlFor="username">Name</label>
            <input
              type="text"
              id="username"
              name="username"
              value={formData.username}
              onChange={handleChange}
              required
            />
          </div>
          <div className="form-group">
            <label htmlFor="description">Description</label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleChange}
            />
          </div>
          <div className="modal-actions">
            <button type="button" onClick={onClose}>Cancel</button>
            <button type="submit">Save</button>
          </div>
        </form>
      </div>
    </Modal>
  );
}

export default ProfileModal;
