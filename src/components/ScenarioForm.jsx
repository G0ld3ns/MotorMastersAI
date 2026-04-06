import React from 'react';
import PropTypes from 'prop-types';
import { Form, Input, Button } from 'antd';

const ScenarioForm = ({ onSubmit }) => {
  const handleSubmit = async (values) => {
    try {
      await onSubmit(values);
    } catch (err) { // catch block including parameter
      console.error('Error submitting form:', err);
    }
  };  

  return (
    <Form onFinish={handleSubmit}>
      <Form.Item
        name="name"
        label="Scenario Name"
        rules={[{ required: true, message: 'Please input the scenario name!' }]}
      >
        <Input />
      </Form.Item>
      <Form.Item>
        <Button type="primary" htmlType="submit">
          Submit
        </Button>
      </Form.Item>
    </Form>
  );
};

ScenarioForm.propTypes = {
  onSubmit: PropTypes.func.isRequired,
};

export default ScenarioForm;